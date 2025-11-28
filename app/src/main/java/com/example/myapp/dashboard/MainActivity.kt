package com.example.myapp.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp.auth.LoginActivity
import com.example.myapp.dashboard.fragments.*
import com.example.myapp.databinding.ActivityMainBinding
import com.example.myapp.repository.AuthRepository
import com.example.myapp.service.FirebaseAuthService
import com.example.myapp.service.FirestoreService
import com.example.myapp.utils.AuthManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var authManager: AuthManager
    private lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authManager = AuthManager(this)
        val authService = FirebaseAuthService()
        val firestoreService = FirestoreService()
        authRepository = AuthRepository(authService, firestoreService)

        // Check authentication - if not logged in, go to login
        if (!authManager.isLoggedIn() && !authRepository.isLoggedIn()) {
            redirectToLogin()
            return
        }

        setupToolbar()
        setupBottomNavigation()

        // Load home fragment by default
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(binding.fragmentContainer.id, HomeFragment())
                .commit()
        }
    }

    private fun redirectToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                com.example.myapp.R.id.nav_home -> {
                    supportFragmentManager.beginTransaction()
                        .replace(binding.fragmentContainer.id, HomeFragment())
                        .commit()
                    true
                }
                com.example.myapp.R.id.nav_categories -> {
                    supportFragmentManager.beginTransaction()
                        .replace(binding.fragmentContainer.id, CategoriesFragment())
                        .commit()
                    true
                }
                com.example.myapp.R.id.nav_cart -> {
                    supportFragmentManager.beginTransaction()
                        .replace(binding.fragmentContainer.id, CartFragment())
                        .commit()
                    true
                }
                com.example.myapp.R.id.nav_profile -> {
                    supportFragmentManager.beginTransaction()
                        .replace(binding.fragmentContainer.id, ProfileFragment())
                        .commit()
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Double-check authentication when activity resumes
        if (!authManager.isLoggedIn() && !authRepository.isLoggedIn()) {
            redirectToLogin()
        }
    }
}