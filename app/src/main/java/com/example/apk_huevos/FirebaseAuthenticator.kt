package com.example.apk_huevos

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

object FirebaseAuthenticator {

    private const val TAG = "FirebaseAuthenticator"

    // Obtener la instancia de FirebaseAuth
    private val auth: FirebaseAuth by lazy { Firebase.auth }
    private val db = Firebase.firestore

    /**
     * Registra un nuevo usuario con email y contraseña y guarda datos adicionales en Firestore.
     * Devuelve un Par con un booleano de éxito y un mensaje de error opcional.
     */
    suspend fun registerUser(
        email: String,
        password: String,
        nombre: String,
        apellido: String,
        direccion: String,
        tipo: String,
        identificador: String // Teléfono o Cédula
    ): Pair<Boolean, String?> {
        return try {
            Log.d(TAG, "Intentando registrar usuario: $email")
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user
            if (user != null) {
                val userMap = hashMapOf(
                    "nombre" to nombre,
                    "apellido" to apellido,
                    "direccion" to direccion,
                    "tipo" to tipo,
                    if (tipo == "Vendedor") "telefono" to identificador else "cedula" to identificador
                )
                db.collection("users").document(user.uid).set(userMap).await()
                Log.d(TAG, "¡Usuario registrado exitosamente y datos guardados!")
                Pair(true, null)
            } else {
                Pair(false, "No se pudo crear el usuario.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error en el registro: ${e.message}", e)
            Pair(false, e.message)
        }
    }

    /**
     * Inicia sesión con un usuario existente.
     * Devuelve true si el login es exitoso, false en caso contrario.
     */
    suspend fun loginUser(email: String, password: String): Boolean {
        return try {
            Log.d(TAG, "Intentando iniciar sesión con: $email")
            auth.signInWithEmailAndPassword(email, password).await()
            Log.d(TAG, "¡Login exitoso!")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error en el login: ${e.message}", e)
            false
        }
    }

    /**
     * Cierra la sesión del usuario actual.
     */
    fun logout() {
        Log.d(TAG, "Cerrando sesión...")
        auth.signOut()
    }

    /**
     * Comprueba si hay un usuario actualmente logueado.
     */
    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    /**
     * Obtiene el tipo de usuario ("Comprador" o "Vendedor") desde Firestore.
     * Devuelve el tipo de usuario o null si no se encuentra o hay un error.
     */
    suspend fun getUserType(): String? {
        val user = auth.currentUser
        return if (user != null) {
            try {
                val document = db.collection("users").document(user.uid).get().await()
                document.getString("tipo")
            } catch (e: Exception) {
                Log.e(TAG, "Error al obtener el tipo de usuario: ${e.message}", e)
                null
            }
        } else {
            null
        }
    }
}
