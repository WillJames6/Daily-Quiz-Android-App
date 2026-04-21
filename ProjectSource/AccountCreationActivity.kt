package com.example.mobileappsdevcw

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class AccountCreationActivity : AppCompatActivity() {
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.account_creation)  //Account creation activity is put on screen


        // Initializing SharedPreferences
        sharedPreferences = getSharedPreferences("UserPreferences", MODE_PRIVATE)

        // Finding all views in the corresponding xml file
        val usernameEditText = findViewById<EditText>(R.id.usernameEditText)
        val timePicker = findViewById<TimePicker>(R.id.timePicker)
        val difficultySeekBar = findViewById<SeekBar>(R.id.difficultySeekBar)
        val generalKnowledgeCheckBox = findViewById<CheckBox>(R.id.checkBoxGeneralKnowledge)
        val scienceCheckBox = findViewById<CheckBox>(R.id.checkBoxScience)
        val sportsCheckBox = findViewById<CheckBox>(R.id.checkBoxSports)
        val geographyCheckBox = findViewById<CheckBox>(R.id.checkBoxGeography)
        val animalCheckBox = findViewById<CheckBox>(R.id.checkBoxAnimal)
        val politicsCheckBox = findViewById<CheckBox>(R.id.checkBoxPolitics)
        val historyCheckBox = findViewById<CheckBox>(R.id.checkBoxHistory)
        val entertainmentCheckBox = findViewById<CheckBox>(R.id.checkBoxEntertainment)
        val numberOfQuestionsEditText = findViewById<EditText>(R.id.editTextNumber)
        val confirmButton = findViewById<Button>(R.id.confirmButton)
        val backButton = findViewById<Button>(R.id.backButton)

        // Variables for preferences
        var selectedTime = ""
        var selectedDifficulty = 0

        // TimePicker Listener
        timePicker.setOnTimeChangedListener { _, hourOfDay, minute ->
            selectedTime = "$hourOfDay:${if (minute < 10) "0$minute" else minute}"
        }

        // SeekBar Listener for the difficulty
        difficultySeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                selectedDifficulty = progress
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Back button listener
        backButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        // Confirm Button Listener
        confirmButton.setOnClickListener {
            val username = usernameEditText.text.toString()

            if (username.isBlank()) {
                Toast.makeText(this, "Please enter a username", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            // Checks to see what questions the user wants
            val isGeneralKnowledgeChecked = generalKnowledgeCheckBox.isChecked
            val isScienceChecked = scienceCheckBox.isChecked
            val isEntertainmentChecked = entertainmentCheckBox.isChecked
            val isSportsChecked = sportsCheckBox.isChecked
            val isGeographyChecked = geographyCheckBox.isChecked
            val isAnimalChecked = animalCheckBox.isChecked
            val isPoliticsChecked = politicsCheckBox.isChecked
            val isHistoryChecked = historyCheckBox.isChecked
            val numberOfQuestions = numberOfQuestionsEditText.text.toString()

            if (numberOfQuestions.isBlank()) {
                Toast.makeText(this, "Please enter the number of questions", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Save user-specific preferences
            savePreferences(
                username,
                selectedTime,
                selectedDifficulty,
                numberOfQuestions,
                isGeneralKnowledgeChecked,
                isScienceChecked,
                isEntertainmentChecked,
                isSportsChecked,
                isGeographyChecked,
                isAnimalChecked,
                isPoliticsChecked,
                isHistoryChecked
            )

            logSharedPreferences()

            Toast.makeText(this, "Account created successfully for $username!", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun savePreferences(
        username: String,
        selectedTime: String,
        selectedDifficulty: Int,
        numberOfQuestions: String,
        isGeneralKnowledgeChecked: Boolean,
        isScienceChecked: Boolean,
        isEntertainmentChecked: Boolean,
        isSportsChecked: Boolean,
        isGeographyChecked: Boolean,
        isAnimalChecked: Boolean,
        isPoliticsChecked: Boolean,
        isHistoryChecked: Boolean
    ) {
        val editor = sharedPreferences.edit()

        // Retrieve all existing users' data
        val allUsersData = JSONObject(sharedPreferences.getString("users", "{}") ?: "{}")

        // Create a list of selected categories
        val selectedCategories = mutableListOf<String>()
        if (isGeneralKnowledgeChecked) selectedCategories.add("General Knowledge")
        if (isScienceChecked) selectedCategories.add("Science")
        if (isEntertainmentChecked) selectedCategories.add("Entertainment")
        if (isSportsChecked) selectedCategories.add("Sports")
        if (isGeographyChecked) selectedCategories.add("Geography")
        if (isAnimalChecked) selectedCategories.add("Animal")
        if (isPoliticsChecked) selectedCategories.add("Politics")
        if (isHistoryChecked) selectedCategories.add("History")

        // Log the selected categories for debugging
        Log.d("SavePreferences", "Categories to save: $selectedCategories")

        // Create a JSON object for the user's preferences
        val userPreferences = JSONObject()
        userPreferences.put("selectedTime", selectedTime)
        userPreferences.put("selectedDifficulty", selectedDifficulty)
        userPreferences.put("numberOfQuestions", numberOfQuestions)
        userPreferences.put("selectedCategories", JSONArray(selectedCategories)) // Save as JSON array

        // Add or update the user's preferences
        allUsersData.put(username, userPreferences)

        // Save back to SharedPreferences
        editor.putString("users", allUsersData.toString())
        editor.apply()
    }


    private fun logSharedPreferences() {
        val allUsersData = JSONObject(sharedPreferences.getString("users", "{}") ?: "{}")
        Log.d("SharedPreferences", "All Users Data: $allUsersData")
    }

}
