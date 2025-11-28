package com.example.myapp.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapp.databinding.ActivityRegisterBinding
import com.example.myapp.dashboard.MainActivity
import com.example.myapp.repository.AuthRepository
import com.example.myapp.service.FirebaseAuthService
import com.example.myapp.service.FirestoreService
import com.example.myapp.utils.AuthManager
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var authManager: AuthManager
    private lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authManager = AuthManager(this)
        val authService = FirebaseAuthService()
        val firestoreService = FirestoreService()
        authRepository = AuthRepository(authService, firestoreService)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.ivBack.setOnClickListener {
            finish()
        }

        binding.btnRegister.setOnClickListener {
            register()
        }

        binding.tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun register() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showToast("Please fill all required fields")
            return
        }

        if (password.length < 6) {
            showToast("Password must be at least 6 characters")
            return
        }

        if (password != confirmPassword) {
            showToast("Passwords do not match")
            return
        }

        if (!binding.cbTerms.isChecked) {
            showToast("Please agree to the Terms of Service")
            return
        }

        binding.btnRegister.text = "Creating account..."
        binding.btnRegister.isEnabled = false

        lifecycleScope.launch {
            try {
                val result = authRepository.register(name, email, password)
                if (result.isSuccess) {
                    val user = result.getOrNull()
                    if (user != null) {
                        authManager.saveUser(user)
                        showToast("Account created successfully!")
                        redirectToMainActivity()
                    } else {
                        showToast("Registration failed: No user data")
                    }
                } else {
                    showToast("Registration failed: ${result.exceptionOrNull()?.message}")
                }
            } catch (e: Exception) {
                showToast("Error: ${e.message}")
            } finally {
                binding.btnRegister.text = "Create Account"
                binding.btnRegister.isEnabled = true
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