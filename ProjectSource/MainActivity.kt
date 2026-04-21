package com.example.mobileappsdevcw

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.home_screen)

        // Initializes the views for the screen
        val createAccountButton = findViewById<Button>(R.id.createAccountButton)
        val loginButton = findViewById<Button>(R.id.logInButton)
        val leaderboardButton = findViewById<Button>(R.id.leaderboardButton)

        // Leaderboard button listener
        leaderboardButton.setOnClickListener {
            val intent = Intent(this, LeaderboardActivity::class.java)
            startActivity(intent)
        }

        // Create account button listener
        createAccountButton.setOnClickListener {
            val intent = Intent(this, AccountCreationActivity::class.java)
            startActivity(intent)
        }

        // Login button listener
        loginButton.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }
}
