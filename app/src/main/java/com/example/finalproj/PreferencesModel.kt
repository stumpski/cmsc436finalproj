package com.example.finalproj

import android.content.Context
import android.content.SharedPreferences

class PreferencesModel {

    private val preferences: SharedPreferences

    constructor(context: Context) {
        preferences = context.getSharedPreferences(
            "UserPreferences", Context.MODE_PRIVATE
        )
    }

    fun setDarkMode(enabled: Boolean) {
        val editor: SharedPreferences.Editor = preferences.edit()
        editor.putBoolean("darkMode", enabled)
        editor.apply()
    }

    fun getDarkMode(): Boolean {
        return preferences.getBoolean("darkMode", true)
    }

    fun setDefaultSort(sort: String) {
        val editor: SharedPreferences.Editor = preferences.edit()
        editor.putString("defaultSort", sort)
        editor.apply()
    }

    fun getDefaultSort(): String {
        val sort: String? = preferences.getString("defaultSort", "Newest")

        if (sort == null) {
            return "Newest"
        }
        else {
            return sort
        }
    }
}