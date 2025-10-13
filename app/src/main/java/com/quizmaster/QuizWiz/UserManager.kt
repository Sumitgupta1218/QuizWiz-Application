package com.quizmaster.QuizWiz

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class UserManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("quiz_master_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_CURRENT_USER = "current_user"
        private const val KEY_USER_PREFIX = "user_"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
    }

    fun registerUser(username: String, password: String): Boolean {
        // Check if user already exists
        if (userExists(username)) {
            return false
        }

        // Save user credentials
        prefs.edit {
            putString("$KEY_USER_PREFIX$username", password)
        }

        return true
    }

    fun loginUser(username: String, password: String): Boolean {
        val storedPassword = prefs.getString("$KEY_USER_PREFIX$username", null)

        if (storedPassword != null && storedPassword == password) {
            // Save current user session
            prefs.edit {
                putString(KEY_CURRENT_USER, username)
                putBoolean(KEY_IS_LOGGED_IN, true)
            }
            return true
        }

        return false
    }

    fun resetPassword(username: String, newPassword: String): Boolean {
        // Check if user exists
        if (!userExists(username)) {
            return false
        }

        // Update user's password
        prefs.edit {
            putString("$KEY_USER_PREFIX$username", newPassword)
        }

        return true
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getCurrentUser(): String? {
        return prefs.getString(KEY_CURRENT_USER, null)
    }

    fun logoutUser() {
        prefs.edit {
            putBoolean(KEY_IS_LOGGED_IN, false)
            putString(KEY_CURRENT_USER, null)
        }
    }

    fun userExists(username: String): Boolean {
        return prefs.contains("$KEY_USER_PREFIX$username")
    }

    @SuppressLint("UseKtx")
    fun saveQuizResult(score: Int, totalQuestions: Int) {
        val currentUser = getCurrentUser()
        if (currentUser != null) {
            val timestamp = System.currentTimeMillis()
            prefs.edit()
                .putInt("${currentUser}_last_score", score)
                .putInt("${currentUser}_last_total", totalQuestions)
                .putLong("${currentUser}_last_attempt", timestamp)
                .apply()
        }
    }
}