package com.example.myapp.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapp.dashboard.MainActivity
import com.example.myapp.databinding.ActivityLoginBinding
import com.example.myapp.repository.AuthRepository
import com.example.myapp.service.FirebaseAuthService
import com.example.myapp.service.FirestoreService
import com.example.myapp.utils.AuthManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var authManager: AuthManager
    private val authService = FirebaseAuthService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authManager = AuthManager(this)

        // Check if already logged in
        if (authService.isLoggedIn() || authManager.isLoggedIn()) {
            redirectToMainActivity()
            return
        }

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            login()
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }

    private fun login() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            showToast("Please fill all fields")
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Please enter a valid email address")
            return
        }

        binding.btnLogin.text = "Signing in..."
        binding.btnLogin.isEnabled = false

        lifecycleScope.launch {
            try {
                val authRepository = AuthRepository(authService, FirestoreService())
                val result = authRepository.login(email, password)

                if (result.isSuccess) {
                    val user = result.getOrNull()
                    if (user != null) {
                        // Save user locally
                        authManager.saveUser(user)
                        showToast("Login successful!")
                        redirectToMainActivity()
                    } else {
                        showToast("Login failed: No user data")
                    }
                } else {
                    val error = result.exceptionOrNull()
                    showToast("Login failed: ${error?.message ?: "Invalid credentials"}")
                }
            } catch (e: Exception) {
                showToast("Error: ${e.message ?: "Something went wrong"}")
            } finally {
                binding.btnLogin.text = "Sign In"
                binding.btnLogin.isEnabled = true
            }
        }
    }

    private fun redirectToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}