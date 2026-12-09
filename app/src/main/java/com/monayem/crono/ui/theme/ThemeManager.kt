package com.monayem.crono.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ThemeSettings(
    val themeStyle: String = "MATERIAL3",
    val mode: String = "SYSTEM",
)

class ThemeManager private constructor(context: Context) {
    private val prefs =
        context.applicationContext.getSharedPreferences(
            "crono_theme_settings",
            Context.MODE_PRIVATE
        )

    private val _themeSettings = MutableStateFlow(readSettings())
    val themeSettings: StateFlow<ThemeSettings> = _themeSettings.asStateFlow()

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        _themeSettings.value = readSettings()
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun saveThemeStyle(style: String) {
        prefs.edit { putString("theme_style", style) }
    }

    fun saveMode(mode: String) {
        prefs.edit { putString("theme_mode", mode) }
    }

    private fun readSettings(): ThemeSettings {
        return ThemeSettings(
            themeStyle = prefs.getString("theme_style", "MATERIAL3") ?: "MATERIAL3",
            mode = prefs.getString("theme_mode", "SYSTEM") ?: "SYSTEM",
        )
    }

    fun getSettings(): ThemeSettings = _themeSettings.value

    companion object {
        @Volatile
        private var INSTANCE: ThemeManager? = null

        fun getInstance(context: Context): ThemeManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ThemeManager(context).also { INSTANCE = it }
            }
        }
    }
}
