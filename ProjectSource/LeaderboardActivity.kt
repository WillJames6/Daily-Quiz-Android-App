package com.example.mobileappsdevcw

import android.os.Bundle
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.content.SharedPreferences
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button

class LeaderboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)
        val backButton: Button = findViewById(R.id.backButton)

        // Initialize SharedPreferences
        val sharedPreferences = getSharedPreferences("AppPreferences", MODE_PRIVATE)

        // Get all the keys in SharedPreferences
        val allKeys = sharedPreferences.all.keys

        // Create a list to store user data
        val leaderboardData = mutableListOf<Pair<String, Int>>()

        // Loop through all keys and calculate average scores
        for (key in allKeys) {
            if (key.endsWith("_totalPercentage")) {
                val username = key.removeSuffix("_totalPercentage")
                val totalPercentage = sharedPreferences.getInt(key, 0)
                val attemptCount = sharedPreferences.getInt(username + "_attemptCount", 0)

                if (attemptCount > 0) {
                    val averageScore = totalPercentage / attemptCount
                    leaderboardData.add(Pair(username, averageScore))
                }
            }
        }

        // Sort the leaderboard data by average score in descending order
        val sortedLeaderboard = leaderboardData.sortedByDescending { it.second }

        // Find the ListView from the layout
        val leaderboardListView: ListView = findViewById(R.id.leaderboardListView)
        val leaderboardAdapter = LeaderboardAdapter(this, sortedLeaderboard)
        leaderboardListView.adapter = leaderboardAdapter

        // Listener for the back button
        backButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java) //Takes the user back to the home screen
            startActivity(intent)
        }
    }


}


class LeaderboardAdapter(private val context: Context, private val data: List<Pair<String, Int>>) : BaseAdapter() {

    // Various getters for the class
    override fun getCount(): Int {
        return data.size
    }

    override fun getItem(position: Int): Any {
        return data[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_leaderboard, parent, false)

        // Get the username and average score for the current position
        val user = data[position]

        val usernameTextView: TextView = view.findViewById(R.id.usernameTextView)
        val averageScoreTextView: TextView = view.findViewById(R.id.averageScoreTextView)

        usernameTextView.text = user.first
        averageScoreTextView.text = "Average: ${user.second}%"

        return view
    }
}

