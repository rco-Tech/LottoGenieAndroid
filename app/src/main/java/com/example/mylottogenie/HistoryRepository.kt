package com.example.mylottogenie

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import com.example.mylottogenie.HistoryItem
import com.example.mylottogenie.HistoryStorage


object  HistoryRepository {
    private val _history = mutableStateListOf<HistoryItem>()
    val history: List<HistoryItem> = _history

    private var context: Context? = null

    fun init(context: Context) {
        this.context = context
        _history.addAll(HistoryStorage.loadHistory(context))
    }

    fun addToHistory(lotteryName: String, numbers: List<Int>) {
        _history.add(0, HistoryItem(lotteryName, numbers))
        context?.let { HistoryStorage.saveHistory(it, _history) }
    }

    fun clearHistory() {
        _history.clear()
        context?.let { HistoryStorage.saveHistory(it, _history) }
    }
}