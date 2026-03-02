package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.adapter.ExpenseAdapter
import com.example.myapplication.database.DatabaseHelper
import com.example.myapplication.model.Category
import com.example.myapplication.model.Expense

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ExpenseAdapter
    private val WEEKLY_BUDGET = 5000.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        val categories = getCategories()
        val expenses = getExpenses()

        adapter = ExpenseAdapter(expenses, categories)
        findViewById<RecyclerView>(R.id.rvExpenses).layoutManager = LinearLayoutManager(this)
        findViewById<RecyclerView>(R.id.rvExpenses).adapter = adapter

        updateBudget()

        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            startActivity(Intent(this, AddExpenseActivity::class.java))
        }

        findViewById<Button>(R.id.btnStats).setOnClickListener {
            startActivity(Intent(this, StatsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.updateData(getExpenses())
        updateBudget()
    }

    private fun getCategories(): List<Category> {
        val list = mutableListOf<Category>()
        val cursor = dbHelper.readableDatabase.rawQuery("SELECT * FROM categories", null)
        while (cursor.moveToNext()) {
            list.add(Category(cursor.getInt(0), cursor.getString(1), cursor.getString(2)))
        }
        cursor.close()
        return list
    }

    private fun getExpenses(): List<Expense> {
        val list = mutableListOf<Expense>()
        val cursor = dbHelper.readableDatabase.rawQuery(
            "SELECT * FROM expenses ORDER BY date DESC", null)
        while (cursor.moveToNext()) {
            list.add(Expense(
                cursor.getInt(0),
                cursor.getInt(1),
                cursor.getDouble(2),
                cursor.getLong(3),
                cursor.getString(4)
            ))
        }
        cursor.close()
        return list
    }

    private fun updateBudget() {
        val weekAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000)
        val cursor = dbHelper.readableDatabase.rawQuery(
            "SELECT SUM(amount) FROM expenses WHERE date >= ?", arrayOf(weekAgo.toString()))

        var spent = 0.0
        if (cursor.moveToFirst()) spent = cursor.getDouble(0)
        cursor.close()

        val remaining = WEEKLY_BUDGET - spent
        findViewById<TextView>(R.id.tvBudget).text =
            "Осталось: ${String.format("%.0f", remaining)} из ${String.format("%.0f", WEEKLY_BUDGET)} ₽"

        val progress = ((spent / WEEKLY_BUDGET) * 100).toInt()
        findViewById<ProgressBar>(R.id.progressBudget).progress = progress.coerceIn(0, 100)
    }
}