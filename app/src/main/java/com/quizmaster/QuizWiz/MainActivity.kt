package com.quizmaster.QuizWiz

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.io.InputStream

class MainActivity : AppCompatActivity() {

    private lateinit var welcomeText: TextView
    private lateinit var questionText: TextView
    private lateinit var optionsGroup: RadioGroup
    private lateinit var option1: RadioButton
    private lateinit var option2: RadioButton
    private lateinit var option3: RadioButton
    private lateinit var option4: RadioButton
    private lateinit var nextButton: Button
    private lateinit var restartButton: Button
    private lateinit var logoutButton: Button
    private lateinit var scoreText: TextView
    private lateinit var questionCountText: TextView
    private lateinit var timerText: TextView

    private var allQuestions: JSONArray? = null
    private var selectedQuestions: JSONArray? = null
    private var currentQuestionIndex = 0
    private var score = 0
    private val QUESTIONS_TO_SHOW = 10
    private lateinit var userManager: UserManager

    // Timer variables
    private var countDownTimer: CountDownTimer? = null
    private val QUIZ_DURATION_MILLIS = 300000L // 5 minutes (300 seconds)
    private var timeLeftInMillis = QUIZ_DURATION_MILLIS
    private var quizStarted = false

    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        userManager = UserManager(this)

        // Check if user is logged in
        if (!userManager.isLoggedIn()) {
            redirectToLogin()
            return
        }

        setContentView(R.layout.activity_main)

        try {
            initializeViews()
            setupWelcomeMessage()
            loadQuestionsFromJson()

            // Hide quiz elements initially
            hideQuizElements()

            // Show ready dialog
            showReadyDialog()

        } catch (e: Exception) {
            Log.e(TAG, "Error in onCreate: ${e.message}", e)
            Toast.makeText(this, "Error initializing app: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun hideQuizElements() {
        questionText.visibility = View.GONE
        optionsGroup.visibility = View.GONE
        nextButton.visibility = View.GONE
        questionCountText.visibility = View.GONE
        scoreText.visibility = View.GONE
        timerText.visibility = View.GONE
    }

    private fun showQuizElements() {
        questionText.visibility = View.VISIBLE
        optionsGroup.visibility = View.VISIBLE
        nextButton.visibility = View.VISIBLE
        questionCountText.visibility = View.VISIBLE
        scoreText.visibility = View.VISIBLE
        timerText.visibility = View.VISIBLE
    }

    private fun showReadyDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("QuizMaster")
        builder.setMessage("Are you ready to start the quiz?\n\n" +
                "• 10 random questions\n" +
                "• 5 minutes time limit\n" +
                "• Quiz will auto-submit when time is up")
        builder.setCancelable(false)

        builder.setPositiveButton("Start Quiz") { dialog, _ ->
            dialog.dismiss()
            startQuiz()
        }

        builder.setNegativeButton("Not Yet") { dialog, _ ->
            dialog.dismiss()
            Toast.makeText(this, "Take your time. Click 'Start Quiz' when ready.", Toast.LENGTH_LONG).show()
            showStartButton()
        }

        val dialog = builder.create()
        dialog.show()
    }

    private fun showStartButton() {
        // Show a start button instead of questions
        nextButton.visibility = View.VISIBLE
        nextButton.text = "Start Quiz"
        nextButton.setOnClickListener {
            showReadyDialog()
        }
    }

    private fun startQuiz() {
        quizStarted = true

        // Select random questions
        selectRandomQuestions()

        // Show quiz elements
        showQuizElements()

        // Reset button click listener
        nextButton.setOnClickListener { handleNextQuestion() }

        // Display first question and start timer
        displayCurrentQuestion()
        startTimer()

        Toast.makeText(this, "Quiz Started! Good luck!", Toast.LENGTH_SHORT).show()
        Log.d(TAG, "Quiz started with $QUESTIONS_TO_SHOW random questions")
    }

    private fun selectRandomQuestions() {
        try {
            allQuestions?.let { questions ->
                val totalAvailable = questions.length()

                if (totalAvailable <= QUESTIONS_TO_SHOW) {
                    // If we have 10 or fewer questions, use all of them
                    selectedQuestions = questions
                    Log.d(TAG, "Using all $totalAvailable questions")
                } else {
                    // Select random questions
                    selectedQuestions = JSONArray()
                    val usedIndices = mutableSetOf<Int>()

                    while (usedIndices.size < QUESTIONS_TO_SHOW) {
                        val randomIndex = (0 until totalAvailable).random()
                        if (!usedIndices.contains(randomIndex)) {
                            usedIndices.add(randomIndex)
                            selectedQuestions?.put(questions.getJSONObject(randomIndex))
                        }
                    }

                    Log.d(TAG, "Selected $QUESTIONS_TO_SHOW random questions from $totalAvailable")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error selecting random questions: ${e.message}", e)
            selectedQuestions = allQuestions
        }
    }

    private fun redirectToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    @SuppressLint("SetTextI18n")
    private fun setupWelcomeMessage() {
        val currentUser = userManager.getCurrentUser()
        welcomeText.text = "Welcome, $currentUser!"
    }

    private fun initializeViews() {
        try {
            welcomeText = findViewById(R.id.welcomeText)
                ?: throw IllegalStateException("welcomeText not found")

            questionText = findViewById(R.id.questionText)
                ?: throw IllegalStateException("questionText not found")

            optionsGroup = findViewById(R.id.optionsGroup)
                ?: throw IllegalStateException("optionsGroup not found")

            option1 = findViewById(R.id.option1)
                ?: throw IllegalStateException("option1 not found")

            option2 = findViewById(R.id.option2)
                ?: throw IllegalStateException("option2 not found")

            option3 = findViewById(R.id.option3)
                ?: throw IllegalStateException("option3 not found")

            option4 = findViewById(R.id.option4)
                ?: throw IllegalStateException("option4 not found")

            nextButton = findViewById(R.id.nextButton)
                ?: throw IllegalStateException("nextButton not found")

            restartButton = findViewById(R.id.restartButton)
                ?: throw IllegalStateException("restartButton not found")

            logoutButton = findViewById(R.id.logoutButton)
                ?: throw IllegalStateException("logoutButton not found")

            scoreText = findViewById(R.id.scoreText)
                ?: throw IllegalStateException("scoreText not found")

            questionCountText = findViewById(R.id.questionCountText)
                ?: throw IllegalStateException("questionCountText not found")

            timerText = findViewById(R.id.timerText)
                ?: throw IllegalStateException("timerText not found")

            nextButton.setOnClickListener { handleNextQuestion() }
            restartButton.setOnClickListener { restartQuiz() }
            logoutButton.setOnClickListener { handleLogout() }

            // Initially hide restart button
            restartButton.visibility = View.GONE

            Log.d(TAG, "All views initialized successfully")

        } catch (e: Exception) {
            Log.e(TAG, "Error initializing views: ${e.message}", e)
            throw e
        }
    }

    private fun startTimer() {
        countDownTimer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateTimerText()
            }

            override fun onFinish() {
                timeLeftInMillis = 0
                updateTimerText()
                onTimerFinished()
            }
        }.start()

        Log.d(TAG, "Timer started for ${QUIZ_DURATION_MILLIS / 1000} seconds")
    }

    @SuppressLint("SetTextI18n")
    private fun updateTimerText() {
        val minutes = (timeLeftInMillis / 1000) / 60
        val seconds = (timeLeftInMillis / 1000) % 60
        val timeFormatted = String.format("Time: %02d:%02d", minutes, seconds)
        timerText.text = timeFormatted

        // Change color when time is running out (less than 1 minute)
        if (timeLeftInMillis < 60000) {
            timerText.setTextColor(getColor(android.R.color.holo_red_dark))
        }
    }

    private fun onTimerFinished() {
        Toast.makeText(this, "Time's up! Quiz ended automatically.", Toast.LENGTH_LONG).show()

        // Disable all interactions
        nextButton.isEnabled = false
        optionsGroup.isEnabled = false
        for (i in 0 until optionsGroup.childCount) {
            optionsGroup.getChildAt(i).isEnabled = false
        }

        // Show final results after a short delay
        timerText.postDelayed({
            showFinalResults()
        }, 1500)

        Log.d(TAG, "Timer finished - Quiz auto-ended")
    }

    private fun handleLogout() {
        if (quizStarted) {
            // Show confirmation dialog if quiz is in progress
            AlertDialog.Builder(this)
                .setTitle("Logout Confirmation")
                .setMessage("Quiz is in progress. Are you sure you want to logout? Your progress will be lost.")
                .setPositiveButton("Logout") { _, _ ->
                    performLogout()
                }
                .setNegativeButton("Cancel", null)
                .show()
        } else {
            performLogout()
        }
    }

    private fun performLogout() {
        stopTimer()
        userManager.logoutUser()
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        redirectToLogin()
    }

    private fun stopTimer() {
        countDownTimer?.cancel()
        Log.d(TAG, "Timer stopped")
    }

    private fun loadQuestionsFromJson() {
        try {
            val inputStream: InputStream = assets.open("questions.json")
            val size = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()

            val jsonString = String(buffer, Charsets.UTF_8)
            val jsonObject = JSONObject(jsonString)
            allQuestions = jsonObject.getJSONArray("questions")
            val totalLoaded = allQuestions?.length() ?: 0

            Log.d(TAG, "Loaded $totalLoaded questions from JSON")

        } catch (e: IOException) {
            Log.w(TAG, "Could not load questions.json, using default questions", e)
            createDefaultQuestions()
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing JSON: ${e.message}", e)
            createDefaultQuestions()
        }
    }

    private fun createDefaultQuestions() {
        val defaultJson = """
        {
          "questions": [
            {
              "question": "What is 2 + 2?",
              "options": ["3", "4", "5", "6"],
              "correctAnswer": 1
            },
            {
              "question": "What is the capital of France?",
              "options": ["London", "Paris", "Berlin", "Madrid"],
              "correctAnswer": 1
            },
            {
              "question": "What is the largest planet in our solar system?",
              "options": ["Earth", "Mars", "Jupiter", "Saturn"],
              "correctAnswer": 2
            },
            {
              "question": "Who painted the Mona Lisa?",
              "options": ["Vincent van Gogh", "Leonardo da Vinci", "Pablo Picasso", "Michelangelo"],
              "correctAnswer": 1
            },
            {
              "question": "What is the square root of 64?",
              "options": ["6", "7", "8", "9"],
              "correctAnswer": 2
            },
            {
              "question": "Which programming language is known as the 'mother of all languages'?",
              "options": ["C", "Java", "Python", "Assembly"],
              "correctAnswer": 0
            },
            {
              "question": "What is the chemical symbol for gold?",
              "options": ["Go", "Gd", "Au", "Ag"],
              "correctAnswer": 2
            },
            {
              "question": "In which year did World War II end?",
              "options": ["1944", "1945", "1946", "1947"],
              "correctAnswer": 1
            },
            {
              "question": "What is the speed of light in vacuum?",
              "options": ["300,000 km/s", "150,000 km/s", "450,000 km/s", "600,000 km/s"],
              "correctAnswer": 0
            },
            {
              "question": "Which planet is known as the Red Planet?",
              "options": ["Venus", "Mars", "Mercury", "Jupiter"],
              "correctAnswer": 1
            }
          ]
        }
        """.trimIndent()

        try {
            val jsonObject = JSONObject(defaultJson)
            allQuestions = jsonObject.getJSONArray("questions")
            val totalLoaded = allQuestions?.length() ?: 0
            Log.d(TAG, "Created $totalLoaded default questions")
        } catch (e: Exception) {
            Log.e(TAG, "Error creating default questions: ${e.message}", e)
            Toast.makeText(this, "Failed to load questions", Toast.LENGTH_LONG).show()
        }
    }

    private fun displayCurrentQuestion() {
        try {
            selectedQuestions?.let { questionsArray ->
                if (currentQuestionIndex < questionsArray.length()) {
                    val questionObj = questionsArray.getJSONObject(currentQuestionIndex)
                    val question = questionObj.getString("question")
                    val options = questionObj.getJSONArray("options")

                    // Update UI
                    questionText.text = question
                    option1.text = options.getString(0)
                    option2.text = options.getString(1)
                    option3.text = options.getString(2)
                    option4.text = options.getString(3)

                    // Clear previous selection
                    optionsGroup.clearCheck()

                    // Update question counter
                    questionCountText.text = "Question ${currentQuestionIndex + 1} of $QUESTIONS_TO_SHOW"

                    // Update score display
                    scoreText.text = "Score: $score"

                    // Show next button text
                    nextButton.text = if (currentQuestionIndex == QUESTIONS_TO_SHOW - 1) "Finish Quiz" else "Next Question"

                    Log.d(TAG, "Displayed question ${currentQuestionIndex + 1}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error displaying question: ${e.message}", e)
            Toast.makeText(this, "Error displaying question", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleNextQuestion() {
        try {
            val selectedOptionId = optionsGroup.checkedRadioButtonId

            if (selectedOptionId == -1) {
                Toast.makeText(this, "Please select an option", Toast.LENGTH_SHORT).show()
                return
            }

            // Evaluate answer
            evaluateAnswer(selectedOptionId)

            // Move to next question or show results
            currentQuestionIndex++

            if (currentQuestionIndex < QUESTIONS_TO_SHOW) {
                displayCurrentQuestion()
            } else {
                stopTimer()
                showFinalResults()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error handling next question: ${e.message}", e)
            Toast.makeText(this, "Error processing answer", Toast.LENGTH_SHORT).show()
        }
    }

    private fun evaluateAnswer(selectedOptionId: Int) {
        try {
            selectedQuestions?.let { questionsArray ->
                val questionObj = questionsArray.getJSONObject(currentQuestionIndex)
                val correctAnswer = questionObj.getInt("correctAnswer")

                // Determine which option was selected (0-3)
                val selectedOption = when (selectedOptionId) {
                    R.id.option1 -> 0
                    R.id.option2 -> 1
                    R.id.option3 -> 2
                    R.id.option4 -> 3
                    else -> -1
                }

                if (selectedOption == correctAnswer) {
                    score++
                    Toast.makeText(this, "Correct! ✓", Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "Correct answer! Score: $score")
                } else {
                    Toast.makeText(this, "Wrong answer ✗", Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "Wrong answer. Score: $score")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error evaluating answer: ${e.message}", e)
        }
    }

    private fun showFinalResults() {
        try {
            // Navigate to Results Activity
            val intent = Intent(this, ResultActivity::class.java)
            intent.putExtra("score", score)
            intent.putExtra("totalQuestions", QUESTIONS_TO_SHOW)

            // Calculate time taken
            val timeTaken = QUIZ_DURATION_MILLIS - timeLeftInMillis
            val minutesTaken = (timeTaken / 1000) / 60
            val secondsTaken = (timeTaken / 1000) % 60
            val timeString = String.format("%02d:%02d", minutesTaken, secondsTaken)
            intent.putExtra("timeTaken", timeString)

            startActivity(intent)
            finish()

            Log.d(TAG, "Quiz completed. Final score: $score/$QUESTIONS_TO_SHOW, Time: $timeString")

        } catch (e: Exception) {
            Log.e(TAG, "Error showing final results: ${e.message}", e)
        }
    }

    private fun restartQuiz() {
        try {
            // Stop existing timer
            stopTimer()

            // Reset quiz state
            currentQuestionIndex = 0
            score = 0
            timeLeftInMillis = QUIZ_DURATION_MILLIS
            quizStarted = false

            // Hide quiz elements
            hideQuizElements()

            // Reset button
            restartButton.visibility = View.GONE

            // Show ready dialog again
            showReadyDialog()

            Log.d(TAG, "Quiz restarted")

        } catch (e: Exception) {
            Log.e(TAG, "Error restarting quiz: ${e.message}", e)
            Toast.makeText(this, "Error restarting quiz", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onBackPressed() {
        if (quizStarted) {
            AlertDialog.Builder(this)
                .setTitle("Exit Quiz")
                .setMessage("Are you sure you want to exit? Your progress will be lost.")
                .setPositiveButton("Exit") { _, _ ->
                    super.onBackPressed()
                }
                .setNegativeButton("Cancel", null)
                .show()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopTimer()
        Log.d(TAG, "Activity destroyed, timer stopped")
    }
}