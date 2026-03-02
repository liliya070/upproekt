package com.example.myapplication.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "expenses.db", null, 1) {

    companion object {
        const val TABLE_CATEGORIES = "categories"
        const val TABLE_EXPENSES = "expenses"
        const val COLUMN_ID = "_id"
        const val COLUMN_NAME = "name"
        const val COLUMN_ICON = "icon"
        const val COLUMN_CATEGORY_ID = "category_id"
        const val COLUMN_AMOUNT = "amount"
        const val COLUMN_DATE = "date"
        const val COLUMN_COMMENT = "comment"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Создание таблицы категорий
        val createCategories = """
            CREATE TABLE $TABLE_CATEGORIES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_ICON TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createCategories)

        // Создание таблицы расходов
        val createExpenses = """
            CREATE TABLE $TABLE_EXPENSES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_CATEGORY_ID INTEGER NOT NULL,
                $COLUMN_AMOUNT REAL NOT NULL,
                $COLUMN_DATE INTEGER NOT NULL,
                $COLUMN_COMMENT TEXT
            )
        """.trimIndent()
        db.execSQL(createExpenses)

        // Добавляем начальные категории
        addCategory(db, "Продукты", "🛒")
        addCategory(db, "Транспорт", "🚗")
        addCategory(db, "Кафе", "🍔")
        addCategory(db, "Развлечения", "🎬")
        addCategory(db, "Другое", "📦")
    }

    private fun addCategory(db: SQLiteDatabase, name: String, icon: String) {
        val values = ContentValues().apply {
            put(COLUMN_NAME, name)
            put(COLUMN_ICON, icon)
        }
        db.insert(TABLE_CATEGORIES, null, values)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXPENSES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CATEGORIES")
        onCreate(db)
    }
}