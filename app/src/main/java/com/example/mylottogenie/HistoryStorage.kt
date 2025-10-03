package com.example.mylottogenie

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

object HistoryStorage {
    private const val FILE_NAME = "history.json"

    fun saveHistory(context: Context, history: List<HistoryItem>) {
        val gson = Gson()
        val json = gson.toJson(history)
        val file = File(context.filesDir, FILE_NAME)
        file.writeText(json)
    }

    fun loadHistory(context: Context): List<HistoryItem> {
        val file = File(context.filesDir, FILE_NAME)
        if (!file.exists()) {
            return emptyList()
        }
        val json = file.readText()
        val gson = Gson()
        val type = object : TypeToken<List<HistoryItem>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
}