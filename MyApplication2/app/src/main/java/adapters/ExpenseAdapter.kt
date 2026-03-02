package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Expense
import com.example.myapplication.model.Category
import java.util.*

class ExpenseAdapter(
    private var expenses: List<Expense>,
    private var categories: List<Category>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<Any>()

    init {
        groupExpenses()
    }

    fun updateData(newExpenses: List<Expense>) {
        expenses = newExpenses
        groupExpenses()
        notifyDataSetChanged()
    }

    private fun groupExpenses() {
        items.clear()

        val today = getTodayDate()
        val yesterday = getYesterdayDate()

        val todayList = mutableListOf<Expense>()
        val yesterdayList = mutableListOf<Expense>()
        val earlierList = mutableListOf<Expense>()

        expenses.forEach { expense ->
            when (expense.date) {
                today -> todayList.add(expense)
                yesterday -> yesterdayList.add(expense)
                else -> earlierList.add(expense)
            }
        }

        if (todayList.isNotEmpty()) {
            items.add("СЕГОДНЯ")
            items.addAll(todayList)
        }
        if (yesterdayList.isNotEmpty()) {
            items.add("ВЧЕРА")
            items.addAll(yesterdayList)
        }
        if (earlierList.isNotEmpty()) {
            items.add("РАНЕЕ")
            items.addAll(earlierList)
        }
    }

    private fun getTodayDate(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun getYesterdayDate(): Long = getTodayDate() - (24 * 60 * 60 * 1000)

    override fun getItemViewType(position: Int): Int {
        return if (items[position] is String) 0 else 1
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == 0) {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_header, parent, false)
            HeaderViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_expense, parent, false)
            ExpenseViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is HeaderViewHolder) {
            holder.bind(items[position] as String)
        } else if (holder is ExpenseViewHolder) {
            holder.bind(items[position] as Expense)
        }
    }

    override fun getItemCount() = items.size

    inner class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvHeader = itemView as TextView
        fun bind(text: String) = tvHeader.setText(text)
    }

    inner class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvIcon = itemView.findViewById<TextView>(R.id.tvIcon)
        private val tvCategory = itemView.findViewById<TextView>(R.id.tvCategory)
        private val tvComment = itemView.findViewById<TextView>(R.id.tvComment)
        private val tvAmount = itemView.findViewById<TextView>(R.id.tvAmount)

        fun bind(expense: Expense) {
            val category = categories.find { it.id == expense.categoryId }
            tvIcon.text = category?.icon ?: "📦"
            tvCategory.text = category?.name ?: "Другое"
            tvComment.text = expense.comment
            tvAmount.text = String.format("%.0f ₽", expense.amount)
        }
    }
}