package com.example.finalproj

import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class LoginActivity : AppCompatActivity() {

    private val model: AuthModel = AuthModel()

    override fun onCreate (savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (model.isLoggedIn()) {
            openMainActivity()
            return
        }

        setContentView(R.layout.activity_login)

        val emailInput = findViewById<EditText>(R.id.emailEditText)
        val passwordInput = findViewById<EditText>(R.id.passwordEditText)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val registerText = findViewById<TextView>(R.id.registerTextView)

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if ( email.isNotEmpty() && password.isNotEmpty()) {
                model.login(email, password, { success, error ->
                    if (success) {
                        openHomeScreen()
                    }
                    else {
                        Toast.makeText(this, error?: "Login Failed", Toast.LENGTH_SHORT).show()
                    }
                })
            }
            else {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }
        }

        registerText.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun openHomeScreen() {
        // REGISTERACTIVITY IS A PLACEHOLDER. IT NEEDS TO BE CHANGED TO THE ACTUAL HOMESCREEN
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
        finish()
    }
}