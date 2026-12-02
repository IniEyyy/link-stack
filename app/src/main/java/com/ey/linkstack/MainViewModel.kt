package com.ey.linkstack

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var selected by mutableStateOf(setOf<Long>())
        private set

    var headerEnabled by mutableStateOf(prefs.getBoolean("header_enabled", true))
        private set

    var headerText by mutableStateOf(prefs.getString("header_text", DEFAULT_HEADER) ?: DEFAULT_HEADER)
        private set

    fun toggle(id: Long) {
        selected = if (id in selected) selected - id else selected + id
    }

    fun selectAll(items: List<Item>) {
        selected = items.map { it.id }.toSet()
    }

    fun clearSelection() {
        selected = emptySet()
    }

    fun deleteSelected() {
        Store.delete(selected)
        selected = emptySet()
    }

    fun changeHeaderEnabled(v: Boolean) {
        headerEnabled = v
        prefs.edit().putBoolean("header_enabled", v).apply()
    }

    fun changeHeaderText(v: String) {
        headerText = v
        prefs.edit().putString("header_text", v).apply()
    }
}
