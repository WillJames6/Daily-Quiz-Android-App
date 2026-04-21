package com.example.mobileappsdevcw

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login_screen)

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("UserPreferences", MODE_PRIVATE)

        // Initialize Views
        val usernameEditText = findViewById<EditText>(R.id.usernameEditText)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val backButton = findViewById<Button>(R.id.backButton1)

        // Login Button Listener
        loginButton.setOnClickListener {
            val username = usernameEditText.text.toString()

            if (username.isBlank()) {
                // Log and show toast for blank username
                Log.d("LoginActivity", "Username is blank")
                Toast.makeText(this, "Please enter a username", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Retrieve all users data from SharedPreferences
            val allUsersData = JSONObject(sharedPreferences.getString("users", "{}") ?: "{}")
            Log.d("LoginActivity", "All Users Data: $allUsersData")

            // Check if the user exists in SharedPreferences
            if (allUsersData.has(username)) {
                // User exists, save username in SharedPreferences for later use
                try {
                    val editor = sharedPreferences.edit()
                    editor.putString("username", username)  // Save the username
                    editor.apply()
                    Log.d("LoginActivity", "Username $username saved in SharedPreferences")

                    val intent = Intent(this, AnswerScreenActivity::class.java)
                    intent.putExtra("username", username)
                    startActivity(intent)
                    finish()  // Close the login activity
                    Log.d("LoginActivity", "Navigating to AnswerScreenActivity")
                } catch (e: Exception) {
                    Log.e("LoginActivity", "Error saving username in SharedPreferences: ${e.message}")
                    Toast.makeText(this, "Error occurred while logging in. Please try again.", Toast.LENGTH_SHORT).show()
                }
            } else {
                // Log and show toast for user not found
                Log.d("LoginActivity", "User $username not found")
                Toast.makeText(this, "User not found. Please create an account.", Toast.LENGTH_SHORT).show()
            }


        }

        // Listener for the back button
        backButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()

        }
    }
}
