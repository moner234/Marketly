package com.example.myapp.repository

import com.example.myapp.model.Product
import com.example.myapp.service.FirestoreService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ProductRepository(private val firestoreService: FirestoreService) {

    suspend fun initializeSampleData() {
        firestoreService.addSampleProducts()
    }

    fun getProducts(): Flow<List<Product>> = flow {
        try {
            val products = firestoreService.getProducts()
            emit(products)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    fun getProductsByCategory(category: String): Flow<List<Product>> = flow {
        try {
            val products = firestoreService.getProductsByCategory(category)
            emit(products)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    suspend fun getProductById(productId: String): Product? {
        return null
    }
}