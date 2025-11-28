package com.example.myapp.model

data class Product(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val originalPrice: Double = 0.0,
    val discount: Int = 0,
    val imageUrl: String = "",
    val rating: Float = 0f,
    val sold: Int = 0,
    val category: String = "",
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    // No-argument constructor for Firestore
    constructor() : this("", "", 0.0, 0.0, 0, "", 0f, 0, "", "", 0L)
}