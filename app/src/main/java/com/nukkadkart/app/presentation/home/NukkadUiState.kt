package com.nukkadkart.app.presentation.home
import com.nukkadkart.app.core.utils.Constants
import com.nukkadkart.app.domain.model.CartItem
import com.nukkadkart.app.domain.model.Product
import com.nukkadkart.app.domain.model.Shop
import com.nukkadkart.app.domain.model.ShopCategory

data class NukkadUiState(
    val isLoading: Boolean = false,
    val selectedCategory: ShopCategory = ShopCategory.ALL,
    val shops: List<Shop> = emptyList(),
    val featuredProducts: List<Product> = emptyList(),
    val cartItems: Map<String, CartItem> = emptyMap(),
    val errorMessage: String? = null
) {
    // Computed properties (Single Source of Truth)
    val itemTotal: Double
        get() = cartItems.values.sumOf { it.product.price * it.quantity }

    val totalCartCount: Int
        get() = cartItems.values.sumOf { it.quantity }

    val isFreeDeliveryUnlocked: Boolean
        get() = itemTotal >= Constants.FREE_DELIVERY_MIN_AMOUNT

    val amountNeededForFreeDelivery: Double
        get() = (Constants.FREE_DELIVERY_MIN_AMOUNT - itemTotal).coerceAtLeast(0.0)

    val deliveryFee: Double
        get() = if (itemTotal == 0.0 || isFreeDeliveryUnlocked) 0.0 else Constants.STANDARD_DELIVERY_FEE

    val grandTotal: Double
        get() = itemTotal + deliveryFee
}

sealed interface NukkadEvent {
    data class SelectCategory(val category: ShopCategory) : NukkadEvent
    data class AddToCart(val product: Product) : NukkadEvent
    data class RemoveFromCart(val productId: String) : NukkadEvent
    data object PlaceOrder : NukkadEvent
}

sealed interface OneTimeEffect {
    data class ShowToast(val message: String) : OneTimeEffect
}
