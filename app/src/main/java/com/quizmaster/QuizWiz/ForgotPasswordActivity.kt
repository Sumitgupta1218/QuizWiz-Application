package com.quizmaster.QuizWiz

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var usernameEdit: EditText
    private lateinit var newPasswordEdit: EditText
    private lateinit var confirmPasswordEdit: EditText
    private lateinit var resetPasswordButton: Button
    private lateinit var backToLoginLink: TextView
    private lateinit var userManager: UserManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        userManager = UserManager(this)

        initializeViews()
        setupClickListeners()
    }

    private fun initializeViews() {
        usernameEdit = findViewById(R.id.usernameEdit)
        newPasswordEdit = findViewById(R.id.newPasswordEdit)
        confirmPasswordEdit = findViewById(R.id.confirmPasswordEdit)
        resetPasswordButton = findViewById(R.id.resetPasswordButton)
        backToLoginLink = findViewById(R.id.backToLoginLink)
    }

    private fun setupClickListeners() {
        resetPasswordButton.setOnClickListener {
            performPasswordReset()
        }

        backToLoginLink.setOnClickListener {
            navigateToLogin()
        }
    }

    private fun performPasswordReset() {
        val username = usernameEdit.text.toString().trim()
        val newPassword = newPasswordEdit.text.toString().trim()
        val confirmPassword = confirmPasswordEdit.text.toString().trim()

        // Validate input fields
        if (username.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        // Check if user exists
        if (!userManager.userExists(username)) {
            Toast.makeText(this, "Username not found. Please check and try again.", Toast.LENGTH_SHORT).show()
            return
        }

        // Validate password length
        if (newPassword.length < 4) {
            Toast.makeText(this, "Password must be at least 4 characters long", Toast.LENGTH_SHORT).show()
            return
        }

        // Check if passwords match
        if (newPassword != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        // Reset the password
        if (userManager.resetPassword(username, newPassword)) {
            Toast.makeText(this, "Password reset successful! You can now login with your new password.", Toast.LENGTH_LONG).show()
            navigateToLogin()
        } else {
            Toast.makeText(this, "Password reset failed. Please try again.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}