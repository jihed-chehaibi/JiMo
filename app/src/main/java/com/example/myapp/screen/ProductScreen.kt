package com.example.myapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.myapp.model.Product
import com.example.myapp.network.ProductApiService

import kotlinx.coroutines.launch

@Composable
fun ProductScreen(navController: androidx.navigation.NavController) {
    val scope = rememberCoroutineScope()
    var allProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    var displayedProducts by remember { mutableStateOf<List<Product>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }


    val pageSize = 5
    var currentPage by remember { mutableStateOf(0) }

    fun loadProducts() {
        scope.launch {
            try {
                val api = ProductApiService.create()
                allProducts = api.getProducts()
                val nextItems = allProducts.take((currentPage + 1) * pageSize)
                displayedProducts = nextItems
                isLoading = false
            } catch (e: Exception) {
                error = e.message
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        loadProducts()
    }

    Scaffold(

    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> CircularProgressIndicator(color = Color(0xFF1976D2))
                error != null -> Text(text = "Erreur : $error", color = Color.Red)
                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    items(displayedProducts) { product ->
                        ProductItemPro(product)
                    }


                    if (displayedProducts.size < allProducts.size) {
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    currentPage += 1
                                    val nextItems = allProducts.take((currentPage + 1) * pageSize)
                                    displayedProducts = nextItems
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF002984)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 50.dp)
                                    .height(45.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(text = "Charger plus", color = Color.White, fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductItemPro(product: Product) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            // Image produit avec default si vide
            val imageUrl = product.images.firstOrNull()?.takeIf { it.isNotBlank() } ?: "https://placehold.co/600x400"
            Image(
                painter = rememberAsyncImagePainter(model = imageUrl),
                contentDescription = product.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = product.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${product.price} €",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = Color(0xFF1976D2)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = product.description,
                fontSize = 14.sp,
                color = Color.Gray,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { /* TODO: Détails ou ajout panier */ },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Voir Détails", color = Color.White, fontSize = 14.sp)
            }
        }
    }
}
