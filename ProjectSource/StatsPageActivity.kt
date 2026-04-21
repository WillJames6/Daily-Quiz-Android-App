package com.example.mobileappsdevcw

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class StatsPageActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.stats_page)

        val numberOfCorrectAnswersTextView = findViewById<TextView>(R.id.numberOfCorrectAnswers)
        val userNameTextView = findViewById<TextView>(R.id.accountName)
        val below50Text = findViewById<TextView>(R.id.below50)
        val averagePercentageTextView = findViewById<TextView>(R.id.averagePercentage)
        val settingsButton = findViewById<TextView>(R.id.settingsButton)
        val changeAccountButton = findViewById<TextView>(R.id.changeAccountButton)
        val leaderboardButton = findViewById<Button>(R.id.leaderboardButton)

        // Retrieve the data from the Intent
        val numberOfCorrectAnswers = intent.getIntExtra("NUMBER_OF_CORRECT_ANSWERS", 0)
        val username = intent.getStringExtra("USERNAME")

        // Display the number of correct answers in the TextView
        numberOfCorrectAnswersTextView.text = "You got: $numberOfCorrectAnswers%"
        userNameTextView.text = "Stats for: $username"

        // Shows the user a message if the % is below 50
        if (numberOfCorrectAnswers < 50) {
            below50Text.visibility = View.VISIBLE
        }

        // Retrieve the SharedPreferences to calculate the average percentage
        val sharedPreferences = getSharedPreferences("AppPreferences", MODE_PRIVATE)
        val editor = sharedPreferences.edit()

        // Use a unique key for each user's data
        val totalPercentageKey = username + "_totalPercentage"
        val attemptCountKey = username + "_attemptCount"

        // Get previously stored total percentage and count for the user
        val totalPercentage = sharedPreferences.getInt(totalPercentageKey, 0)
        val attemptCount = sharedPreferences.getInt(attemptCountKey, 0)

        // Update total percentage and attempt count for the user
        val updatedTotalPercentage = totalPercentage + numberOfCorrectAnswers
        val updatedAttemptCount = attemptCount + 1

        // Save the updated values back to SharedPreferences
        editor.putInt(totalPercentageKey, updatedTotalPercentage)
        editor.putInt(attemptCountKey, updatedAttemptCount)
        editor.apply()

        // Calculate and display the average percentage for the user
        val averagePercentage = updatedTotalPercentage / updatedAttemptCount
        averagePercentageTextView.text = "Average Percentage: $averagePercentage%"

        // Settings and account change buttons
        settingsButton.setOnClickListener { v: View? ->
            val intent = Intent(this, AccountCreationActivity::class.java)
            startActivity(intent)
        }

        changeAccountButton.setOnClickListener { v: View? ->
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        leaderboardButton.setOnClickListener {
            val intent = Intent(this, LeaderboardActivity::class.java)
            startActivity(intent)
        }
    }
}