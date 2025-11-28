package com.example.myapp.dashboard.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.myapp.auth.LoginActivity
import com.example.myapp.databinding.FragmentProfileBinding
import com.example.myapp.service.FirebaseAuthService
import com.example.myapp.service.FirestoreService
import com.example.myapp.utils.AuthManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var authManager: AuthManager
    private val authService = FirebaseAuthService()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        authManager = AuthManager(requireContext())
        loadUserData()
        setupClickListeners()
    }

    private fun loadUserData() {
        val user = authManager.getCurrentUser()
        if (user != null) {
            binding.tvName.text = user.name
            binding.tvEmail.text = user.email
        } else {
            // If no user data in local storage, try to get from Firebase
            val currentUser = authService.getCurrentUser()
            currentUser?.let { firebaseUser ->
                binding.tvName.text = firebaseUser.displayName ?: "User"
                binding.tvEmail.text = firebaseUser.email ?: "No email"
            } ?: run {
                // If no user at all, redirect to login
                redirectToLogin()
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }

        binding.ordersItem.setOnClickListener {
            Toast.makeText(requireContext(), "Orders feature coming soon!", Toast.LENGTH_SHORT).show()
        }

        binding.wishlistItem.setOnClickListener {
            Toast.makeText(requireContext(), "Wishlist feature coming soon!", Toast.LENGTH_SHORT).show()
        }

        binding.settingsItem.setOnClickListener {
            Toast.makeText(requireContext(), "Settings feature coming soon!", Toast.LENGTH_SHORT).show()
        }

        binding.helpItem.setOnClickListener {
            Toast.makeText(requireContext(), "Help & Support feature coming soon!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { dialog, which ->
                logout()
            }
            .setNegativeButton("Cancel") { dialog, which ->
                dialog.dismiss()
            }
            .show()
    }

    private fun logout() {
        try {
            // Clear Firebase authentication
            authService.logout()

            // Clear local storage
            authManager.logout()

            // Show success message
            Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()

            // Redirect to login
            redirectToLogin()

        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Logout failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun redirectToLogin() {
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}