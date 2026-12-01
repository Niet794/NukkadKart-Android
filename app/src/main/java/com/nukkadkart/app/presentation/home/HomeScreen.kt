package com.nukkadkart.app.presentation.home

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.nukkadkart.app.core.utils.Constants
import com.nukkadkart.app.domain.model.Product
import com.nukkadkart.app.domain.model.Shop
import com.nukkadkart.app.domain.model.ShopCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: NukkadViewModel = viewModel()) {
    // Lifecycle-aware state collection
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Side-Effect for One-Time SharedFlow events (Toast)
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is OneTimeEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("NukkadKart", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Local Kirana • Medical • Readymade", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            )
        },
        bottomBar = {
            if (state.totalCartCount > 0) {
                FreeDeliveryCartBar(
                    state = state,
                    onPlaceOrder = { viewModel.onEvent(NukkadEvent.PlaceOrder) }
                )
            }
        }
    ) { paddingValues ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Category Filter Chips
                item(key = "categories", contentType = "category_row") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ShopCategory.entries, key = { it.name }) { category ->
                            val isSelected = state.selectedCategory == category
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.onEvent(NukkadEvent.SelectCategory(category)) },
                                label = { Text(category.title) }
                            )
                        }
                    }
                }

                // 2. Nearby Shops Header
                item(key = "shops_header", contentType = "header") {
                    Text("Nearby Mohalla Shops", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }

                // 3. Shops List (Optimized with unique key & contentType)
                items(
                    items = state.shops,
                    key = { shop -> shop.id },
                    contentType = { "shop_card" }
                ) { shop ->
                    ShopCard(shop = shop)
                }

                // 4. Quick Order Products Header
                item(key = "products_header", contentType = "header") {
                    Text("Quick Essentials (Free Delivery ₹150+)", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }

                // 5. Products List
                items(
                    items = state.featuredProducts,
                    key = { product -> product.id },
                    contentType = { "product_card" }
                ) { product ->
                    val qty = state.cartItems[product.id]?.quantity ?: 0
                    ProductCard(
                        product = product,
                        quantity = qty,
                        onAdd = { viewModel.onEvent(NukkadEvent.AddToCart(product)) },
                        onRemove = { viewModel.onEvent(NukkadEvent.RemoveFromCart(product.id)) }
                    )
                }
            }
        }
    }
}

@Composable
fun ShopCard(shop: Shop) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = shop.imageUrl,
                contentDescription = shop.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(shop.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("${shop.category.title} • ${shop.distanceKm} km away", fontSize = 13.sp, color = Color.Gray)
                Text("⭐ ${shop.rating} • ${shop.deliveryTimeMins} mins", fontSize = 13.sp, color = Color(0xFF2E7D32))
            }
        }
    }
}

@Composable
fun ProductCard(product: Product, quantity: Int, onAdd: () -> Unit, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(product.unit, fontSize = 12.sp, color = Color.Gray)
                Text("₹${product.price.toInt()}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            if (quantity == 0) {
                Button(onClick = onAdd, shape = RoundedCornerShape(8.dp)) {
                    Text("ADD")
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onRemove() }.padding(horizontal = 8.dp))
                    Text("$quantity", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                    Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onAdd() }.padding(horizontal = 8.dp))
                }
            }
        }
    }
}

@Composable
fun FreeDeliveryCartBar(state: NukkadUiState, onPlaceOrder: () -> Unit) {
    // Smooth Progress & Color Animation for ₹150 Free Delivery Bar
    val progress by animateFloatAsState(
        targetValue = (state.itemTotal / Constants.FREE_DELIVERY_MIN_AMOUNT).toFloat()
            .coerceIn(0f, 1f),
        label = "free_delivery_progress"
    )
    val bannerColor by animateColorAsState(
        targetValue = if (state.isFreeDeliveryUnlocked) Color(0xFF1B5E20) else Color(0xFFE65100),
        label = "banner_color"
    )

    Surface(shadowElevation = 8.dp) {
        Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
            // Dynamic Threshold Message
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bannerColor)
                    .padding(vertical = 6.dp, horizontal = 16.dp)
            ) {
                val msg = if (state.isFreeDeliveryUnlocked) {
                    "🎉 Yay! FREE Delivery Unlocked (Saved ₹${Constants.STANDARD_DELIVERY_FEE.toInt()})"
                } else {
                    "Add items worth ₹${state.amountNeededForFreeDelivery.toInt()} more for FREE Delivery!"
                }
                Text(msg, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())

            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "${state.totalCartCount} Items • Total: ₹${state.grandTotal.toInt()}",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (state.isFreeDeliveryUnlocked) "Delivery: FREE" else "Includes ₹${state.deliveryFee.toInt()} delivery fee",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                Button(onClick = onPlaceOrder) {
                    Text("Place Order")
                }
            }
        }
    }
}