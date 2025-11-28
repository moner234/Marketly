package com.example.myapp.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.myapp.model.User
import org.json.JSONObject

class AuthManager(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    fun saveUser(user: User) {
        val userJson = JSONObject().apply {
            put("id", user.id)
            put("name", user.name)
            put("email", user.email)
            put("phone", user.phone)
            put("profileImage", user.profileImage)
            put("createdAt", user.createdAt)
        }.toString()

        sharedPreferences.edit().putString("current_user", userJson).apply()
    }

    fun getCurrentUser(): User? {
        val userJson = sharedPreferences.getString("current_user", null)
        return if (userJson != null) {
            try {
                val jsonObject = JSONObject(userJson)
                User(
                    id = jsonObject.optString("id", ""),
                    name = jsonObject.optString("name", ""),
                    email = jsonObject.optString("email", ""),
                    phone = jsonObject.optString("phone", ""),
                    profileImage = jsonObject.optString("profileImage", ""),
                    createdAt = jsonObject.optLong("createdAt", System.currentTimeMillis())
                )
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }

    fun isLoggedIn(): Boolean = getCurrentUser() != null

    fun logout() {
        sharedPreferences.edit().remove("current_user").apply()
        sharedPreferences.edit().remove("auth_token").apply()
    }

    fun saveAuthToken(token: String) {
        sharedPreferences.edit().putString("auth_token", token).apply()
    }

    fun getAuthToken(): String? = sharedPreferences.getString("auth_token", null)
}