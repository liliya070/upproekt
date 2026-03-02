package com.example.myapplication

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.database.DatabaseHelper

class StatsActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)

        dbHelper = DatabaseHelper(this)

        val spinner = findViewById<Spinner>(R.id.spinnerPeriod)
        val tvStats = findViewById<TextView>(R.id.tvStats)

        // Создаем список периодов
        val periods = arrayOf("День", "Неделя", "Месяц")

        // Правильное создание адаптера
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, periods)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>,
                                        view: android.view.View,
                                        position: Int,
                                        id: Long) {
                loadStats(position)
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
        }
    }

    private fun loadStats(period: Int) {
        // Ваша логика загрузки статистики
    }
}