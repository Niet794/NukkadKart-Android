package com.nukkadkart.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nukkadkart.app.domain.model.CartItem
import com.nukkadkart.app.domain.model.Product
import com.nukkadkart.app.domain.model.Shop
import com.nukkadkart.app.domain.model.ShopCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NukkadViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(NukkadUiState(isLoading = true))
    val uiState: StateFlow<NukkadUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<OneTimeEffect>()
    val effect = _effect.asSharedFlow()

    private var allShopsCache: List<Shop> = emptyList()

    init {
        loadHyperlocalData()
    }

    private fun loadHyperlocalData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // Parallel async calls simulating Firestore/API fetch on IO dispatcher
                val (shops, products) = coroutineScope {
                    val shopsDeferred = async(Dispatchers.IO) { fetchLocalShops() }
                    val productsDeferred = async(Dispatchers.IO) { fetchLocalProducts() }
                    Pair(shopsDeferred.await(), productsDeferred.await())
                }
                allShopsCache = shops
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        shops = shops,
                        featuredProducts = products
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun onEvent(event: NukkadEvent) {
        when (event) {
            is NukkadEvent.SelectCategory -> {
                val filtered = if (event.category == ShopCategory.ALL) {
                    allShopsCache
                } else {
                    allShopsCache.filter { it.category == event.category }
                }
                _uiState.update { it.copy(selectedCategory = event.category, shops = filtered) }
            }

            is NukkadEvent.AddToCart -> {
                _uiState.update { current ->
                    val updatedCart = current.cartItems.toMutableMap()
                    val existing = updatedCart[event.product.id]
                    updatedCart[event.product.id] = if (existing != null) {
                        existing.copy(quantity = existing.quantity + 1)
                    } else {
                        CartItem(product = event.product, quantity = 1)
                    }
                    current.copy(cartItems = updatedCart)
                }
            }

            is NukkadEvent.RemoveFromCart -> {
                _uiState.update { current ->
                    val updatedCart = current.cartItems.toMutableMap()
                    val existing = updatedCart[event.productId]
                    if (existing != null) {
                        if (existing.quantity > 1) {
                            updatedCart[event.productId] = existing.copy(quantity = existing.quantity - 1)
                        } else {
                            updatedCart.remove(event.productId)
                        }
                    }
                    current.copy(cartItems = updatedCart)
                }
            }

            is NukkadEvent.PlaceOrder -> {
                viewModelScope.launch {
                    val total = _uiState.value.grandTotal
                    _uiState.update { it.copy(cartItems = emptyMap()) }
                    // One-time Toast via SharedFlow (Won't repeat on screen rotation!)
                    _effect.emit(OneTimeEffect.ShowToast("Order Placed! Total Paid: ₹${total.toInt()}"))
                }
            }
        }
    }

    private suspend fun fetchLocalShops(): List<Shop> {
        delay(400) // Simulating network latency
        return listOf(
            Shop("s1", "Sharma Kirana & General Store", ShopCategory.KIRANA, 0.8, 15, 4.6, "https://unsplash.com"),
            Shop("s2", "Sanjeevani 24x7 Medical Hall", ShopCategory.MEDICAL, 1.2, 20, 4.8, "https://unsplash.com"),
            Shop("s3", "Trendz Readymade & Jeans Point", ShopCategory.READYMADE, 1.5, 30, 4.4, "https://unsplash.com")
        )
    }

    private suspend fun fetchLocalProducts(): List<Product> {
        delay(400)
        return listOf(
            Product("p1", "s1", "Aashirvaad Shudh Chakki Atta", 65.0, "1 kg", "https://unsplash.com"),
            Product("p2", "s2", "Dolo 650mg Strip (15 Tabs)", 32.0, "1 Strip", "https://unsplash.com"),
            Product("p3", "s3", "Men's Slim Fit Denim Jeans", 499.0, "Size 32", "https://unsplash.com"),
            Product("p4", "s1", "Amul Taaza Toned Milk", 54.0, "1 Litre", "https://unsplash.com")
        )
    }
}
