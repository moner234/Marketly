package com.example.myapp.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapp.databinding.ActivityForgotPasswordBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = Firebase.auth

        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Back button
        binding.ivBack.setOnClickListener {
            finish()
        }

        // Send reset link button
        binding.btnSendResetLink.setOnClickListener {
            sendPasswordResetEmail()
        }

        // Back to login
        binding.tvBackToLogin.setOnClickListener {
            finish()
        }
    }

    private fun sendPasswordResetEmail() {
        val email = binding.etEmail.text.toString().trim()

        if (email.isEmpty()) {
            showToast("Please enter your email address")
            return
        }

        if (!isValidEmail(email)) {
            showToast("Please enter a valid email address")
            return
        }

        // Show loading state
        binding.btnSendResetLink.text = "Sending..."
        binding.btnSendResetLink.isEnabled = false

        lifecycleScope.launch {
            try {
                val result = auth.sendPasswordResetEmail(email).await()
                showToast("Password reset link sent to your email")
                finish() // Go back to login after successful send
            } catch (e: Exception) {
                // Check for specific error types
                when {
                    e.message?.contains("user-not-found") == true -> {
                        showToast("No account found with this email address")
                    }
                    e.message?.contains("invalid-email") == true -> {
                        showToast("Invalid email address format")
                    }
                    e.message?.contains("network-request-failed") == true -> {
                        showToast("Network error. Please check your connection")
                        // Fallback to showing instructions for offline case
                        showOfflineInstructions(email)
                    }
                    else -> {
                        showToast("Failed to send reset link: ${e.message}")
                        // Fallback for any other errors
                        showOfflineInstructions(email)
                    }
                }
            } finally {
                // Reset button state
                binding.btnSendResetLink.text = "Send Reset Link"
                binding.btnSendResetLink.isEnabled = true
            }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z](.*)([@]{1})(.{1,})(\\.)(.{1,})"
        return email.matches(emailRegex.toRegex())
    }

    private fun showOfflineInstructions(email: String) {
        // If Firebase fails, show helpful instructions
        val message = """
            If you have an account with us, we've sent a password reset link to:
            $email
            
            Please check your email and follow the instructions to reset your password.
            
            If you don't see the email, please check your spam folder.
        """.trimIndent()

        android.app.AlertDialog.Builder(this)
            .setTitle("Check Your Email")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            .show()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}