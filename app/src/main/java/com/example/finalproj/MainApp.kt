package com.example.finalproj

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate

/*
This class is only necessary for dark and light mode support. MainApp makes all the other activities
follow the users selected color mode
 */
class MainApp : Application() {
    override fun onCreate() {
        super.onCreate()

        val preferencesModel: PreferencesModel = PreferencesModel(this)

        if (preferencesModel.getDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_YES
            )
        }
        else {
            AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
            )
        }
    }
}