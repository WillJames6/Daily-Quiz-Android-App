package com.example.mobileappsdevcw

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.CountDownTimer
import android.os.StrictMode
import android.os.StrictMode.ThreadPolicy
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import android.text.Html
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class AnswerScreenActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var questionText: TextView
    var numberOfCorrectAnswers = 0
    var numberOfQuestions = 3
    var numberOfQuestionsLeft = 0



    private lateinit var answerScreenTextView: TextView
    private lateinit var trueButton: Button
    private lateinit var falseButton: Button
    private lateinit var skipButton: Button
    private lateinit var questionCounter: TextView
    private lateinit var factButton: TextView
    private lateinit var settingsButton: Button

    private var startTimeMillis: Long = 0
    private var timer: CountDownTimer? = null

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var username: String
    private var selectedDifficulty = 0
    private var selectedCategories: List<String> = listOf()
    private var correctAnswer = ""

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.answer_screen)



        initializeViews()
        allowNetworkOnMainThread()
        fetchUserPreferences()

        tts = TextToSpeech(this, this)

        fetchQuestion(selectedDifficulty, numberOfQuestions, selectedCategories)
        startTimeMillis = System.currentTimeMillis()


        skipButton.setOnClickListener {
            fetchQuestion(selectedDifficulty, numberOfQuestions, selectedCategories)
        }

    }

    // Initializes all the views
    private fun initializeViews() {
        questionText = findViewById(R.id.questionText)
        answerScreenTextView = findViewById(R.id.answerScreenTextView)
        trueButton = findViewById(R.id.trueButton)
        falseButton = findViewById(R.id.falseButton)
        skipButton = findViewById(R.id.button)
        factButton = findViewById(R.id.factButton)
        questionCounter = findViewById(R.id.questionCounter)
        settingsButton = findViewById(R.id.settingsButton)

    }

    // Gives permissions to the app
    private fun allowNetworkOnMainThread() {
        val policy = ThreadPolicy.Builder().permitAll().build()
        StrictMode.setThreadPolicy(policy)
    }

    // A function to fetch all the user preferences given the username
    private fun fetchUserPreferences() {
        sharedPreferences = getSharedPreferences("UserPreferences", MODE_PRIVATE)
        username = intent.getStringExtra("username").toString()

        val allUsersDataString = sharedPreferences.getString("users", "{}")
        val allUsersData = JSONObject(allUsersDataString ?: "{}")

        if (allUsersData.has(username)) {
            val userPreferences = allUsersData.getJSONObject(username)
            selectedDifficulty = userPreferences.optInt("selectedDifficulty", 0)
            val categoriesJSONArray = userPreferences.optJSONArray("selectedCategories") ?: JSONArray()
            selectedCategories = (0 until categoriesJSONArray.length()).map { categoriesJSONArray.getString(it) }
            numberOfQuestions = userPreferences.optInt("numberOfQuestions", 5)
        } else {
            Toast.makeText(this, "No preferences found for user: $username", Toast.LENGTH_SHORT).show()
        }
    }

    // A function to load a question for the user given their preferences
    private fun fetchQuestion(selectedDifficulty: Int, numberOfQuestions: Int, categories: List<String>) {
        // Sets a number corresponding to the category in line with the apk
        val categoryMap = mapOf(
            "general knowledge" to 9,
            "animal" to 27,
            "sports" to 21,
            "science" to 18,
            "geography" to 22,
            "history" to 23,
            "politics" to 24,
            "entertainment" to 11
        )


        val categoryIds = categories.mapNotNull { categoryMap[it.lowercase()] }
        val difficultyParam = "difficulty=${getDifficultyString(selectedDifficulty)}"
        val numberOfQuestionsParam = "amount=$numberOfQuestions"
        val categoriesParam = if (categoryIds.isNotEmpty()) "&category=${categoryIds.random()}" else ""

        // The URL is made given the preferences by the user
        val urlString = "https://opentdb.com/api.php?$difficultyParam&$numberOfQuestionsParam$categoriesParam"
        Executors.newSingleThreadExecutor().execute {
            try {
                val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                }

                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val results = JSONObject(response).getJSONArray("results")
                    processQuestions(results)
                } else {
                    retryFetchingQuestion()
                }
                connection.disconnect()
            } catch (e: Exception) {
                runOnUiThread { questionText.text = "Error: ${e.message}" }
            }
        }
    }

    // The questions are processed and sent to another function depending on the quesiton type
    private fun processQuestions(results: JSONArray) {
        for (i in 0 until results.length()) {
            val questionObject = results.getJSONObject(i)
            val rawQuestion = questionObject.getString("question")
            val question = Html.fromHtml(rawQuestion, Html.FROM_HTML_MODE_LEGACY).toString() //Cleaning up the text output of the question
            val questionType = questionObject.getString("type")
            correctAnswer = Html.fromHtml(questionObject.getString("correct_answer"), Html.FROM_HTML_MODE_LEGACY).toString() //Saving  the correct answer

            if (questionType == "multiple") {
                val incorrectAnswers = questionObject.getJSONArray("incorrect_answers")
                val options = mutableListOf(correctAnswer).apply {
                    for (j in 0 until incorrectAnswers.length()) {
                        add(Html.fromHtml(incorrectAnswers.getString(j), Html.FROM_HTML_MODE_LEGACY).toString())
                    }
                    shuffle()
                }
                runOnUiThread { setupMultipleChoiceQuestion(question, options) }
            } else if (questionType == "boolean") {
                runOnUiThread { setupBooleanQuestion(question) }
            }
        }
    }

    // If there is an error fetching the question, this function will display that and try and get another one
    private fun retryFetchingQuestion() {
        runOnUiThread {
            questionText.text = "Failed to fetch question. Retrying..."
            fetchQuestion(selectedDifficulty, numberOfQuestions, selectedCategories)
        }
    }

    // Returns a number corresponding to the difficulty selected by the user
    private fun getDifficultyString(difficulty: Int): String {
        return when (difficulty) {
            0 -> "easy"
            1 -> "medium"
            2 -> "hard"
            else -> "easy"
        }
    }

    private fun setupMultipleChoiceQuestion(question: String, options: List<String>) {
        setContentView(R.layout.multiple_choice)
        // Sets up the views that will be used by the activity
        val questionTextView: TextView = findViewById(R.id.questionTextMT)
        val answerTextView: TextView = findViewById(R.id.answerScreenTextViewMT)
        val questionCounter: TextView = findViewById(R.id.questionCounterMT)
        val speakQuesitonButton: Button = findViewById(R.id.speakQuestionButton)
        var timerTextViewMT: TextView = findViewById(R.id.timerTextViewMT)
        val fiftyfifty: Button = findViewById(R.id.fiftyfifty)
        val doublePoints: Button = findViewById(R.id.doublePoints)
        val settingsButtonMT: Button = findViewById(R.id.settingsButtonMT)
        val changeAccountButtonMT: Button = findViewById(R.id.changeAccountButtonMT)


        var isDoublePointsActive = false //A function to test if the double point modifier is active

        val buttons = listOf(
            findViewById<Button>(R.id.choiceButton1),
            findViewById<Button>(R.id.choiceButton2),
            findViewById<Button>(R.id.choiceButton3),
            findViewById<Button>(R.id.choiceButton4)
        )

        questionTextView.text = question
        questionCounter.text = "You have answered $numberOfQuestionsLeft/$numberOfQuestions questions"

        val startTimeMillis: Long = (10 * 1000 * numberOfQuestions.toLong())

        var timer: CountDownTimer? = null
        var isTimerRunning = false

        // Starts the timer for the user
        fun startTimer() {
            if (!isTimerRunning) {
                isTimerRunning = true
                timer = object : CountDownTimer(startTimeMillis, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        val secondsLeft = (millisUntilFinished / 1000).toInt()
                        val minutes = secondsLeft / 60
                        val seconds = secondsLeft % 60
                        timerTextViewMT.text = String.format("%02d:%02d", minutes, seconds)  // Display time
                    }

                    override fun onFinish() {
                        timerTextViewMT.text = "00:00"  // Indicate the timer has finished
                        answerTextView.text = "Time's up! Skipping to the next question."
                        numberOfQuestionsLeft++ // Move to the next question
                        nextQuestion()  // Go to the next question
                        isTimerRunning = false // Reset the flag once the timer finishes
                    }
                }

                timer?.start()
            }
        }

        startTimer()

        // A listener for the 50/50 power up button
        fiftyfifty.setOnClickListener {
            val incorrectAnswers = options.filter { it != correctAnswer }
            val answersToRemove = incorrectAnswers.shuffled().take(2)

            options.forEachIndexed { index, option ->
                if (option == correctAnswer || answersToRemove.contains(option)) {
                    buttons[index].text = option
                    buttons[index].visibility = Button.VISIBLE
                } else {
                    buttons[index].visibility = Button.GONE
                }
            }
        }


        doublePoints.setOnClickListener {
            isDoublePointsActive = true
        }

        settingsButtonMT.setOnClickListener {
            val intent = Intent(this, AccountCreationActivity::class.java)
            startActivity(intent)
        }

        changeAccountButtonMT.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }


        // A listener that will speak the question once pressed
        speakQuesitonButton.setOnClickListener {
            val questionText = questionTextView.text.toString()
            val optionsText = "Options: " + buttons[0].text + ", " + buttons[1].text + ", " + buttons[2].text + ", " + buttons[3].text

            val fullText = questionText + ". " + optionsText

            if (fullText.isNotEmpty()) {
                tts.speak(questionText, TextToSpeech.QUEUE_FLUSH, null, null)
                try {
                    Thread.sleep(500)
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }

                // Now speak the options
                tts.speak(optionsText, TextToSpeech.QUEUE_ADD, null, null)
            } else {
                Toast.makeText(this, "No question to read", Toast.LENGTH_SHORT).show()
            }
        }

        // This gives every button functionality that will handle the correct or incorrect answers
        options.forEachIndexed { index, option ->
            buttons[index].apply {
                text = option
                setOnClickListener {
                     if (option == correctAnswer && isDoublePointsActive) {
                        numberOfCorrectAnswers++
                        numberOfCorrectAnswers++
                         answerTextView.text = "Double Correct!"
                         numberOfQuestionsLeft++
                         nextQuestion()
                    } else if (option !== correctAnswer && isDoublePointsActive){
                        numberOfCorrectAnswers--
                         answerTextView.text = "Double Incorrect!"
                         numberOfQuestionsLeft++
                         nextQuestion()
                    } else if (option == correctAnswer) {
                         numberOfCorrectAnswers++
                         answerTextView.text = "Correct!"
                         numberOfQuestionsLeft++
                         nextQuestion()
                    } else {
                         answerTextView.text = "Incorrect"
                         numberOfQuestionsLeft++
                         nextQuestion()
                    }


                }
            }
        }
    }


    // Uses the multiple choice screen but hides the bottom two buttons
    private fun setupBooleanQuestion(question: String) {

        setContentView(R.layout.multiple_choice)
        val questionTextView: TextView = findViewById(R.id.questionTextMT)
        val answerTextView: TextView = findViewById(R.id.answerScreenTextViewMT)
        val questionCounter: TextView = findViewById(R.id.questionCounterMT)
        val speakQuesitonButton: Button = findViewById(R.id.speakQuestionButton)
        val timerTextViewMT: TextView = findViewById(R.id.timerTextViewMT)


        val buttons = listOf(
            findViewById<Button>(R.id.choiceButton1),
            findViewById<Button>(R.id.choiceButton2),
            findViewById<Button>(R.id.choiceButton3),
            findViewById<Button>(R.id.choiceButton4)
        )


        questionTextView.text = question
        questionCounter.text = "You have answered $numberOfQuestionsLeft/$numberOfQuestions questions"


        buttons[0].apply {
            text = "True"
            setOnClickListener {
                if (text == correctAnswer) {
                    numberOfCorrectAnswers++
                    answerTextView.text = "Correct!"
                    numberOfQuestionsLeft++
                    nextQuestion()
                } else {
                    answerTextView.text = "Incorrect!"
                    numberOfQuestionsLeft++
                    nextQuestion()
                }

            }
        }

        buttons[1].apply {
            text = "False"
            setOnClickListener {
                answerTextView.text = if (text == correctAnswer) {
                    numberOfCorrectAnswers++
                    "Correct!"
                } else {
                    "Incorrect!"
                }
                numberOfQuestionsLeft++
                nextQuestion()
            }
        }

        // Hides the other buttons that wont be used
        buttons[2].apply {
            visibility = Button.GONE
            text = ""
        }

        buttons[3].apply {
            visibility = Button.GONE
            text = ""
        }


        val startTimeMillis: Long = (10000 * numberOfQuestions.toLong())

        val timer = object : CountDownTimer(startTimeMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsLeft = (millisUntilFinished / 1000).toInt()
                val minutes = secondsLeft / 60
                val seconds = secondsLeft % 60
                timerTextViewMT.text = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                answerTextView.text = "Time's up! Incorrect!"
                numberOfQuestionsLeft++
                nextQuestion()
            }
        }

        timer.start()

        speakQuesitonButton.setOnClickListener {
            val text = questionTextView.text.toString() + "Options: True or False"
            if (text.isNotEmpty()) {
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
            } else {
                Toast.makeText(this, "No question to read", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun nextQuestion() {
        if (numberOfQuestionsLeft == numberOfQuestions) {
            val intent = Intent(this, StatsPageActivity::class.java).apply {
                val percentageCorrect = (numberOfCorrectAnswers.toDouble() / numberOfQuestions.toDouble()) * 100
                Log.i("Percentage", numberOfQuestions.toString())
                Log.i("Percentage", numberOfCorrectAnswers.toString())
                Log.i("Percentage", percentageCorrect.toString())
                putExtra("NUMBER_OF_CORRECT_ANSWERS", percentageCorrect.toInt())
                putExtra("USERNAME", username)
            }
            startActivity(intent)
        } else {
            fetchQuestion(selectedDifficulty, numberOfQuestions, selectedCategories)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.ENGLISH)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "Language not supported", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "TextToSpeech initialization failed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }


}

