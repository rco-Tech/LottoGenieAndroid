package com.example.mylottogenie

data class HistoryItem(
    val lotteryName: String,
    val numbers: List<Int>,
    val timestamp: Long = System.currentTimeMillis()
)