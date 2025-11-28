package com.example.myapp.utils

import com.example.myapp.R

object ProductImages {
    val productImageList = listOf(
        R.drawable.ic_product_electronics,
        R.drawable.ic_product_fashion,
        R.drawable.ic_product_home,
        R.drawable.ic_product_placeholder
    )

    val categoryIcons = mapOf(
        "Electronics" to R.drawable.ic_category_electronics,
        "Fashion" to R.drawable.ic_category_fashion,
        "Home" to R.drawable.ic_category_home,
        "Sports" to R.drawable.ic_category_sports,
        "Beauty" to R.drawable.ic_category_beauty
    )

    val uiIcons = mapOf(
        "favorite" to R.drawable.ic_favorite_border,
        "favorite_filled" to R.drawable.ic_favorite_filled,
        "share" to R.drawable.ic_share,
        "cart" to R.drawable.ic_cart,
        "notification" to R.drawable.ic_notifications,
        "settings" to R.drawable.ic_settings,
        "logout" to R.drawable.ic_logout,
        "help" to R.drawable.ic_help,
        "star" to R.drawable.ic_star,
        "star_border" to R.drawable.ic_star_border,
        "add" to R.drawable.ic_add,
        "remove" to R.drawable.ic_remove,
        "close" to R.drawable.ic_close
    )

    fun getRandomProductImage(): Int {
        return productImageList.random()
    }

    fun getCategoryIcon(category: String): Int {
        return categoryIcons[category] ?: R.drawable.ic_product_placeholder
    }

    fun getUIIcon(iconName: String): Int {
        return uiIcons[iconName] ?: R.drawable.ic_product_placeholder
    }
}