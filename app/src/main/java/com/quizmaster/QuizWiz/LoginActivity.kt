package com.quizmaster.QuizWiz

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var usernameEdit: EditText
    private lateinit var passwordEdit: EditText
    private lateinit var loginButton: Button
    private lateinit var registerLink: TextView
    private lateinit var forgotPasswordLink: TextView
    private lateinit var userManager: UserManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        userManager = UserManager(this)

        // Create demo user if it doesn't exist
        createDemoUserIfNeeded()

        // Check if user is already logged in
        if (userManager.isLoggedIn()) {
            navigateToQuiz()
            return
        }

        initializeViews()
        setupClickListeners()
    }

    private fun createDemoUserIfNeeded() {
        // Create a demo user for easy testing
        if (!userManager.userExists("demo")) {
            userManager.registerUser("demo", "demo123")
        }
    }

    private fun initializeViews() {
        usernameEdit = findViewById(R.id.usernameEdit)
        passwordEdit = findViewById(R.id.passwordEdit)
        loginButton = findViewById(R.id.loginButton)
        registerLink = findViewById(R.id.registerLink)
        forgotPasswordLink = findViewById(R.id.forgotPasswordLink)
    }

    private fun setupClickListeners() {
        loginButton.setOnClickListener {
            performLogin()
        }

        registerLink.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        forgotPasswordLink.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
        }
    }

    private fun performLogin() {
        val username = usernameEdit.text.toString().trim()
        val password = passwordEdit.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (userManager.loginUser(username, password)) {
            Toast.makeText(this, "Login successful! Welcome, $username", Toast.LENGTH_SHORT).show()
            navigateToQuiz()
        } else {
            Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToQuiz() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}