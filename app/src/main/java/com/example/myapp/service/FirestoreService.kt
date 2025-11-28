package com.example.myapp.service

import com.example.myapp.model.Product
import com.example.myapp.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class FirestoreService {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    // User operations
    suspend fun createUser(userId: String, user: User) {
        db.collection("users").document(userId).set(user).await()
    }

    suspend fun getUser(userId: String): User? {
        return try {
            db.collection("users").document(userId).get().await().toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    // Product operations
    suspend fun getProducts(): List<Product> {
        return try {
            db.collection("products")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get().await()
                .toObjects(Product::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getProductsByCategory(category: String): List<Product> {
        return try {
            db.collection("products")
                .whereEqualTo("category", category)
                .get().await()
                .toObjects(Product::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Add sample products (for testing)
    suspend fun addSampleProducts() {
        val sampleProducts = listOf(
            Product(
                id = "1",
                name = "Wireless Bluetooth Headphones",
                price = 29.99,
                originalPrice = 49.99,
                discount = 40,
                imageUrl = "",
                rating = 4.5f,
                sold = 1250,
                category = "Electronics",
                description = "High-quality wireless headphones with noise cancellation"
            ),
            Product(
                id = "2",
                name = "Smart Watch Series 5",
                price = 199.99,
                originalPrice = 299.99,
                discount = 33,
                imageUrl = "",
                rating = 4.8f,
                sold = 890,
                category = "Electronics",
                description = "Advanced smartwatch with health monitoring"
            )
        )

        sampleProducts.forEach { product ->
            db.collection("products").document(product.id).set(product).await()
        }
    }
}