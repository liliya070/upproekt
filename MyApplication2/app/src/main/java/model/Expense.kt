package com.example.myapplication.model

data class Expense(
    val id: Int,
    val categoryId: Int,
    val amount: Double,
    val date: Long,
    val comment: String
)