package com.overseer.app

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

object NotificationStorage {
    private const val FILE_NAME = "overseer_notifications.json"
    private val gson = Gson()
    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    fun init(context: Context) {
        val file = File(context.filesDir, FILE_NAME)
        if (file.exists()) {
            try {
                val json = file.readText()
                val type = object : TypeToken<List<NotificationItem>>() {}.type
                val list: List<NotificationItem> = gson.fromJson(json, type) ?: emptyList()
                _notifications.value = list
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addNotification(context: Context, item: NotificationItem) {
        val current = _notifications.value.toMutableList()
        // Hindari duplikasi beruntun yang identik dalam 2 detik
        val isDuplicate = current.firstOrNull()?.let {
            it.packageName == item.packageName &&
            it.title == item.title &&
            it.text == item.text &&
            (item.timestamp - it.timestamp) < 2000
        } ?: false

        if (!isDuplicate) {
            current.add(0, item)
            if (current.size > 2000) {
                current.removeLast()
            }
            _notifications.value = current
            saveToDisk(context, current)
        }
    }

    fun clearAll(context: Context) {
        _notifications.value = emptyList()
        saveToDisk(context, emptyList())
    }

    private fun saveToDisk(context: Context, list: List<NotificationItem>) {
        try {
            val file = File(context.filesDir, FILE_NAME)
            file.writeText(gson.toJson(list))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
