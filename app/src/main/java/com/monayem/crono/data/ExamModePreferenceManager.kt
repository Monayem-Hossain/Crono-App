package com.monayem.crono.data

import android.content.Context

object ExamModePreferenceManager {
    private const val PREFS_NAME = "crono_exam_mode_prefs"
    private const val KEY_IS_EXAM_MODE = "is_exam_mode"

    fun getExamMode(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_IS_EXAM_MODE, false)
    }

    fun setExamMode(context: Context, isExamMode: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_IS_EXAM_MODE, isExamMode).apply()
    }
}
