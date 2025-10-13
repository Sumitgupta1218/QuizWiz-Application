package com.quizmaster.QuizWiz

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class ResultActivity : AppCompatActivity() {
    
    private lateinit var congratulationsText: TextView
    private lateinit var scoreResultText: TextView
    private lateinit var percentageText: TextView
    private lateinit var motivationText: TextView
    private lateinit var retakeQuizButton: Button
    private lateinit var logoutButton: Button
    private lateinit var userManager: UserManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)
        
        userManager = UserManager(this)
        
        initializeViews()
        displayResults()
        setupClickListeners()
    }
    
    private fun initializeViews() {
        congratulationsText = findViewById(R.id.congratulationsText)
        scoreResultText = findViewById(R.id.scoreResultText)
        percentageText = findViewById(R.id.percentageText)
        motivationText = findViewById(R.id.motivationText)
        retakeQuizButton = findViewById(R.id.retakeQuizButton)
        logoutButton = findViewById(R.id.logoutButton)
    }
    
    private fun displayResults() {
        val score = intent.getIntExtra("score", 0)
        val totalQuestions = intent.getIntExtra("totalQuestions", 0)
        val username = userManager.getCurrentUser() ?: "Student"
        
        // Save the quiz result
        userManager.saveQuizResult(score, totalQuestions)
        
        // Calculate percentage
        val percentage = if (totalQuestions > 0) (score * 100) / totalQuestions else 0
        
        // Display congratulations message
        congratulationsText.text = "Congratulations, $username!"
        
        // Display score
        scoreResultText.text = "Your Score: $score out of $totalQuestions"
        
        // Display percentage
        percentageText.text = "Percentage: $percentage%"
        
        // Display motivational message based on performance
        motivationText.text = getMotivationalMessage(percentage)
        
        // Display timestamp
        val currentTime = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault()).format(Date())
        findViewById<TextView>(R.id.timestampText).text = "Completed on: $currentTime"
    }
    
    private fun getMotivationalMessage(percentage: Int): String {
        return when {
            percentage >= 90 -> "🌟 Outstanding! You're a quiz master!"
            percentage >= 80 -> "🎉 Excellent work! You're doing great!"
            percentage >= 70 -> "👍 Good job! Keep up the good work!"
            percentage >= 60 -> "📚 Not bad! A little more study and you'll ace it!"
            percentage >= 50 -> "💪 You're on the right track! Keep practicing!"
            else -> "🚀 Don't give up! Every expert was once a beginner!"
        }
    }
    
    private fun setupClickListeners() {
        retakeQuizButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
        
        logoutButton.setOnClickListener {
            userManager.logoutUser()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
    
    override fun onBackPressed() {
        // Prevent going back to quiz
        super.onBackPressed()
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }
}