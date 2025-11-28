package com.example.myapp.repository

import com.example.myapp.model.User
import com.example.myapp.service.FirebaseAuthService
import com.example.myapp.service.FirestoreService
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val authService: FirebaseAuthService,
    private val firestoreService: FirestoreService
) {

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val loginResult = authService.login(email, password)

            if (loginResult.isSuccess && loginResult.getOrNull() == true) {
                val userId = authService.getCurrentUserId()
                if (userId != null) {
                    // Get user data from Firestore
                    val user = firestoreService.getUser(userId)
                    if (user != null) {
                        Result.success(user)
                    } else {
                        // Create user in Firestore if it doesn't exist
                        val currentUser = authService.getCurrentUser()
                        val newUser = User(
                            id = userId,
                            name = currentUser?.displayName ?: "User",
                            email = currentUser?.email ?: email,
                            phone = currentUser?.phoneNumber ?: "",
                            profileImage = currentUser?.photoUrl?.toString() ?: "",
                            createdAt = System.currentTimeMillis()
                        )
                        firestoreService.createUser(userId, newUser)
                        Result.success(newUser)
                    }
                } else {
                    Result.failure(Exception("User ID not found"))
                }
            } else {
                Result.failure(loginResult.exceptionOrNull() ?: Exception("Login failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<User> {
        return try {
            val registerResult = authService.register(name, email, password)

            if (registerResult.isSuccess && registerResult.getOrNull() == true) {
                val userId = authService.getCurrentUserId()
                if (userId != null) {
                    // Create user in Firestore
                    val user = User(
                        id = userId,
                        name = name,
                        email = email,
                        phone = "",
                        profileImage = "",
                        createdAt = System.currentTimeMillis()
                    )
                    firestoreService.createUser(userId, user)
                    Result.success(user)
                } else {
                    Result.failure(Exception("User registration failed - no user ID"))
                }
            } else {
                Result.failure(registerResult.exceptionOrNull() ?: Exception("Registration failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        authService.logout()
    }

    fun isLoggedIn(): Boolean {
        return authService.isLoggedIn()
    }

    suspend fun resetPassword(email: String): Result<Boolean> {
        return try {
            authService.sendPasswordResetEmail(email)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}