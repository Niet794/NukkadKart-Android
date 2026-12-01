package com.nukkadkart.app.domain.model

import androidx.compose.runtime.Immutable

enum class ShopCategory(val title: String) {
    ALL("All"),
    KIRANA("Kirana"),
    MEDICAL("Medical"),
    READYMADE("Readymade")
}

@Immutable
data class Shop(
    val id: String,
    val name: String,
    val category: ShopCategory,
    val distanceKm: Double,
    val deliveryTimeMins: Int,
    val rating: Double,
    val imageUrl: String,
    val isOpen: Boolean = true
)

@Immutable
data class Product(
    val id: String,
    val shopId: String,
    val name: String,
    val price: Double,
    val unit: String, // e.g., "1 kg", "1 Strip", "Size L"
    val imageUrl: String
)

@Immutable
data class CartItem(
    val product: Product,
    val quantity: Int
)
