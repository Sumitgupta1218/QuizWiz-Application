package com.quizmaster.QuizWiz

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {
    
    private lateinit var usernameEdit: EditText
    private lateinit var passwordEdit: EditText
    private lateinit var confirmPasswordEdit: EditText
    private lateinit var registerButton: Button
    private lateinit var loginLink: TextView
    private lateinit var userManager: UserManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        
        userManager = UserManager(this)
        
        initializeViews()
        setupClickListeners()
    }
    
    private fun initializeViews() {
        usernameEdit = findViewById(R.id.usernameEdit)
        passwordEdit = findViewById(R.id.passwordEdit)
        confirmPasswordEdit = findViewById(R.id.confirmPasswordEdit)
        registerButton = findViewById(R.id.registerButton)
        loginLink = findViewById(R.id.loginLink)
    }
    
    private fun setupClickListeners() {
        registerButton.setOnClickListener {
            performRegistration()
        }
        
        loginLink.setOnClickListener {
            finish() // Go back to login activity
        }
    }
    
    private fun performRegistration() {
        val username = usernameEdit.text.toString().trim()
        val password = passwordEdit.text.toString().trim()
        val confirmPassword = confirmPasswordEdit.text.toString().trim()
        
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (username.length < 3) {
            Toast.makeText(this, "Username must be at least 3 characters long", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (password.length < 4) {
            Toast.makeText(this, "Password must be at least 4 characters long", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (userManager.registerUser(username, password)) {
            Toast.makeText(this, "Registration successful! Please login", Toast.LENGTH_SHORT).show()
            finish() // Go back to login activity
        } else {
            Toast.makeText(this, "Username already exists. Please choose another", Toast.LENGTH_SHORT).show()
        }
    }
}