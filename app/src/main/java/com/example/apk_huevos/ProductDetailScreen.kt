package com.example.apk_huevos

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.apk_huevos.model.Product
import kotlinx.coroutines.launch

@Composable
fun ProductDetailScreen(productId: String, userType: String?, onBack: () -> Unit) {
    var product by remember { mutableStateOf<Product?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(productId) {
        scope.launch {
            isLoading = true
            product = FirebaseRepository.getProductById(productId)
            isLoading = false
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else if (product == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Producto no encontrado")
        }
    } else {
        product?.let { p ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Placeholder for the product image
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_background), // Replace with a real placeholder
                    contentDescription = "Imagen del producto",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(p.name, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(p.description, fontSize = 16.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                Text("$${p.price}", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.weight(1f))

                if (userType == "Comprador") {
                    Button(onClick = { 
                        scope.launch {
                            val (success, errorMessage) = FirebaseRepository.addToCart(productId, 1)
                            if (success) {
                                Toast.makeText(context, "Producto agregado al carrito", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Error: ${errorMessage ?: "Error desconocido"}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }) {
                        Text("Agregar al carrito")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { /* TODO: Contact seller logic */ }) {
                        Text("Contactar vendedor")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onBack) {
                    Text("Volver")
                }
            }
        }
    }
}
