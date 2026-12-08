package com.example.finalproj

import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class RegisterActivity : AppCompatActivity() {

    val model: AuthModel = AuthModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val usernameInput = findViewById<EditText>(R.id.usernameEditText)
        val emailInput = findViewById<EditText>(R.id.emailEditText)
        val passwordInput = findViewById<EditText>(R.id.passwordEditText)
        val registerButton = findViewById<Button>(R.id.registerButton)
        val loginButton = findViewById<TextView>(R.id.loginTextView)

        registerButton.setOnClickListener {
            val username = usernameInput.text.toString()
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }
            else if (password.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            }
            else {
                model.register(email, password, username, {success, error ->
                    if (success) {
                        openHomeScreen()
                    }
                    else {
                        Toast.makeText(this, error?: "Registration Failed", Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }

        loginButton.setOnClickListener {
            finish()
        }
    }

    private fun openHomeScreen() {
        // LOGINACTIVITY IS A PLACEHOLDER. IT NEEDS TO BE CHANGED TO THE ACTUAL HOMESCREEN
        val intent = Intent(this, ProfileActivity::class.java)
        startActivity(intent)
        finish()
    }
}