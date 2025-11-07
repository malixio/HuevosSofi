package com.example.apk_huevos

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.apk_huevos.model.Product
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerScreen(onLogout: () -> Unit, onProductSelected: (String) -> Unit) {
    var isAddingProduct by remember { mutableStateOf(false) }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    // Carga los productos del vendedor cuando se muestra la pantalla o se vuelve de agregar un producto
    LaunchedEffect(isAddingProduct) {
        if (!isAddingProduct) {
            isLoading = true
            scope.launch {
                products = FirebaseRepository.getSellerProducts()
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isAddingProduct) "Agregar Producto" else "Mis Productos") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Text("Cerrar Sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            if (!isAddingProduct) {
                FloatingActionButton(onClick = { isAddingProduct = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar producto")
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            if (isAddingProduct) {
                AddProductScreen(onProductAdded = { isAddingProduct = false })
            } else {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (products.isEmpty()) {
                    Text("No tienes productos publicados. ¡Agrega uno!", modifier = Modifier.align(Alignment.Center))
                } else {
                    LazyColumn {
                        items(products) { product ->
                            Box(modifier = Modifier.clickable { onProductSelected(product.id) }) {
                                ProductItem(product = product)
                            }
                        }
                    }
                }
            }
        }
    }
}
