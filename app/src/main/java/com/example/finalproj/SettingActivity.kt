package com.example.finalproj

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class SettingActivity : AppCompatActivity() {
    private val authModel: AuthModel = AuthModel()
    private lateinit var preferencesModel: PreferencesModel

    private lateinit var backButton: TextView
    private lateinit var darkModeSwitch: Switch
    private lateinit var defaultSortSpinner: Spinner
    private lateinit var logoutButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        preferencesModel = PreferencesModel(this)

        backButton = findViewById<TextView>(R.id.backButton)
        darkModeSwitch = findViewById<Switch>(R.id.darkModeSwitch)
        defaultSortSpinner = findViewById<Spinner>(R.id.defaultSortSpinner)
        logoutButton = findViewById<Button>(R.id.logoutButton)

        setupDarkMode()
        setupDefaultSort()

        backButton.setOnClickListener {
            finish()
        }

        logoutButton.setOnClickListener {
            authModel.logout()

            val intent: Intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK


            startActivity(intent)
            finish()
        }

    }

    fun setupDarkMode() {
        darkModeSwitch.isChecked = preferencesModel.getDarkMode()

        darkModeSwitch.setOnCheckedChangeListener { button, isChecked ->
            preferencesModel.setDarkMode(isChecked)

            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
            else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }
    }

    fun setupDefaultSort() {
        val options: ArrayList<String> = ArrayList()

        options.add("Newest")
        options.add("Oldest")
        options.add("Highest Rated")
        options.add("Lowest Rated")

        val adapter: ArrayAdapter<String> = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, options
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        defaultSortSpinner.adapter = adapter

        val savedSort: String = preferencesModel.getDefaultSort()

        for (i in 0..options.size) {
            if (options[i] == savedSort) {
                defaultSortSpinner.setSelection(i)
                break
            }
        }

        defaultSortSpinner.onItemSelectedListener =
            object: AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (view is TextView) {
                        view.setTextColor(getColor(R.color.text_primary))
                    }

                    preferencesModel.setDefaultSort(options[position])
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                }
            }
    }


}