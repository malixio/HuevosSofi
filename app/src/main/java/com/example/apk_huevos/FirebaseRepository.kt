package com.example.apk_huevos

import android.util.Log
import com.example.apk_huevos.model.CartItem
import com.example.apk_huevos.model.Product
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

object FirebaseRepository {

    private const val TAG = "FirebaseRepository"
    private val db = Firebase.firestore
    private val auth = Firebase.auth

    /**
     * Agrega un nuevo producto a la colección "products" en Firestore.
     */
    suspend fun addProduct(name: String, description: String, price: Double): Pair<Boolean, String?> {
        val currentUser = auth.currentUser ?: return Pair(false, "Usuario no autenticado.")

        return try {
            val product = Product(
                name = name,
                description = description,
                price = price,
                sellerId = currentUser.uid
            )
            db.collection("products").add(product).await()
            Log.d(TAG, "Producto agregado con éxito")
            Pair(true, null)
        } catch (e: Exception) {
            Log.e(TAG, "Error al agregar el producto: ${e.message}", e)
            Pair(false, e.message)
        }
    }

    /**
     * Obtiene la lista de productos de un vendedor desde Firestore.
     */
    suspend fun getSellerProducts(): List<Product> {
        val currentUser = auth.currentUser ?: return emptyList()

        return try {
            val snapshot = db.collection("products")
                .whereEqualTo("sellerId", currentUser.uid)
                .get()
                .await()
            snapshot.documents.mapNotNull { document ->
                document.toObject(Product::class.java)?.copy(id = document.id)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener los productos del vendedor: ${e.message}", e)
            emptyList()
        }
    }

    /**
     * Obtiene todos los productos disponibles de todos los vendedores.
     */
    suspend fun getAllProducts(): List<Product> {
        return try {
            val snapshot = db.collection("products").get().await()
            snapshot.documents.mapNotNull { document ->
                document.toObject(Product::class.java)?.copy(id = document.id)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener todos los productos: ${e.message}", e)
            emptyList()
        }
    }

    /**
     * Obtiene un producto por su ID desde Firestore.
     */
    suspend fun getProductById(productId: String): Product? {
        return try {
            val document = db.collection("products").document(productId).get().await()
            document.toObject(Product::class.java)?.copy(id = document.id)
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener el producto por ID: ${e.message}", e)
            null
        }
    }

    /**
     * Agrega un producto al carrito de compras del usuario.
     * Si el producto ya está en el carrito, actualiza la cantidad.
     */
    suspend fun addToCart(productId: String, quantity: Int): Pair<Boolean, String?> {
        val currentUser = auth.currentUser ?: return Pair(false, "Usuario no autenticado.")

        return try {
            val cartRef = db.collection("users").document(currentUser.uid).collection("cart").document(productId)
            val doc = cartRef.get().await()

            if (doc.exists()) {
                // Si el producto ya existe en el carrito, actualiza la cantidad
                val currentQuantity = doc.getLong("quantity") ?: 0
                cartRef.update("quantity", currentQuantity + quantity).await()
            } else {
                // Si es un producto nuevo, lo agrega al carrito
                cartRef.set(CartItem(productId, quantity)).await()
            }
            Pair(true, null)
        } catch (e: Exception) {
            Log.e(TAG, "Error al agregar al carrito: ${e.message}", e)
            Pair(false, e.message)
        }
    }

    /**
     * Obtiene los productos en el carrito de compras del usuario.
     * @return Una lista de pares, donde cada par contiene el Producto y la cantidad.
     */
    suspend fun getCartItems(): List<Pair<Product, Int>> {
        val currentUser = auth.currentUser ?: return emptyList()

        return try {
            val cartSnapshot = db.collection("users").document(currentUser.uid).collection("cart").get().await()
            val detailedCartItems = mutableListOf<Pair<Product, Int>>()

            for (doc in cartSnapshot.documents) {
                val cartItem = doc.toObject(CartItem::class.java)
                if (cartItem != null) {
                    val product = getProductById(cartItem.productId)
                    if (product != null) {
                        detailedCartItems.add(Pair(product, cartItem.quantity))
                    }
                }
            }
            detailedCartItems
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener los ítems del carrito: ${e.message}", e)
            emptyList()
        }
    }
}
