package com.example.myapplication

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.model.Category
import com.example.myapplication.model.Expense
import java.util.*

class AddExpenseActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var categories: List<Category>
    private var selectedDate = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add)

        dbHelper = DatabaseHelper(this)
        loadCategories()

        findViewById<Button>(R.id.btnDate).setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                cal.set(year, month, day)
                selectedDate = cal.timeInMillis
                Toast.makeText(this, "Дата выбрана", Toast.LENGTH_SHORT).show()
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            saveExpense()
        }
    }

    private fun loadCategories() {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM categories", null)
        categories = mutableListOf()
        while (cursor.moveToNext()) {
            (categories as MutableList).add(
                Category(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2)
                )
            )
        }
        cursor.close()

        val spinner = findViewById<Spinner>(R.id.spinnerCategory)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item,
            categories.map { "${it.icon} ${it.name}" })
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private fun saveExpense() {
        val amount = findViewById<EditText>(R.id.etAmount).text.toString()
        if (amount.isEmpty()) {
            Toast.makeText(this, "Введите сумму", Toast.LENGTH_SHORT).show()
            return
        }

        val expense = Expense(
            id = 0,
            categoryId = categories[findViewById<Spinner>(R.id.spinnerCategory).selectedItemPosition].id,
            amount = amount.toDouble(),
            date = selectedDate,
            comment = findViewById<EditText>(R.id.etComment).text.toString()
        )

        dbHelper.writableDatabase.insert(DatabaseHelper.TABLE_EXPENSES, null,
            android.content.ContentValues().apply {
                put(DatabaseHelper.COLUMN_CATEGORY_ID, expense.categoryId)
                put(DatabaseHelper.COLUMN_AMOUNT, expense.amount)
                put(DatabaseHelper.COLUMN_DATE, expense.date)
                put(DatabaseHelper.COLUMN_COMMENT, expense.comment)
            })

        Toast.makeText(this, "Расход сохранен", Toast.LENGTH_SHORT).show()
        finish()
    }
}