package com.example.apk_huevos

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.apk_huevos.viewmodel.CreateAccountViewModel
import com.example.apk_huevos.viewmodel.RegistrationState
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HuevosSofiTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    var isLoggedIn by remember { mutableStateOf(FirebaseAuthenticator.isUserLoggedIn()) }
    var isCreatingAccount by remember { mutableStateOf(false) }
    var userType by remember { mutableStateOf<String?>(null) }
    var selectedProductId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    if (selectedProductId != null) {
        ProductDetailScreen(
            productId = selectedProductId!!,
            userType = userType,
            onBack = { selectedProductId = null }
        )
    } else {
        if (isLoggedIn) {
            LaunchedEffect(isLoggedIn) { // Se ejecuta cuando isLoggedIn cambia a true
                if (userType == null) {
                    scope.launch {
                        userType = FirebaseAuthenticator.getUserType()
                    }
                }
            }

            when (userType) {
                "Comprador" -> BuyerScreen(
                    onLogout = {
                        FirebaseAuthenticator.logout()
                        isLoggedIn = false
                        userType = null
                    },
                    onProductSelected = { productId -> selectedProductId = productId }
                )
                "Vendedor" -> SellerScreen(
                    onLogout = {
                        FirebaseAuthenticator.logout()
                        isLoggedIn = false
                        userType = null
                    },
                    onProductSelected = { productId -> selectedProductId = productId }
                )
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        } else if (isCreatingAccount) {
            CreateAccountPage(onBackToLogin = { isCreatingAccount = false })
        } else {
            LoginPage(
                onCreateAccount = { isCreatingAccount = true },
                onLoginSuccess = { isLoggedIn = true }
            )
        }
    }
}

@Composable
fun HuevosSofiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFFF8C94E),
            surface = Color.White,
            background = Color(0xFFFFF9E6)
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginPage(onCreateAccount: () -> Unit, onLoginSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Box(
        modifier = Modifier.fillMaxSize().background(brush = Brush.verticalGradient(colors = listOf(Color(0xFFFFF9E6), Color(0xFFF8C94E)))),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.padding(horizontal = 32.dp).shadow(10.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(modifier = Modifier.size(64.dp), shape = CircleShape, color = Color(0xFFF8C94E)) {
                    Box(contentAlignment = Alignment.Center) { Text(text = "🥚", fontSize = 30.sp) }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Huevos Sofi", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF3D3D3D))
                Spacer(modifier = Modifier.height(24.dp))
                OutlinedTextField(
                    value = email, onValueChange = { email = it }, label = { Text("Correo electrónico") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = password, onValueChange = { password = it }, label = { Text("Contraseña") },
                    visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            Toast.makeText(context, "Por favor, introduce email y contraseña", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        scope.launch {
                            val success = FirebaseAuthenticator.loginUser(email, password)
                            if (success) {
                                onLoginSuccess()
                            } else {
                                Toast.makeText(context, "Error en el inicio de sesión. Revisa tus credenciales.", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF8C94E))
                ) {
                    Text(text = "Iniciar sesión", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Crear una cuenta", fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.clickable(onClick = onCreateAccount))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAccountPage(onBackToLogin: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Comprador") } // Valor por defecto
    var numeroTelefono by remember { mutableStateOf("") }
    var cedula by remember { mutableStateOf("") }
    val userTypes = listOf("Comprador", "Vendedor")
    var expanded by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val viewModel: CreateAccountViewModel = viewModel()
    val registrationState by viewModel.registrationState.collectAsState()

    // Efecto para manejar los cambios de estado del registro
    LaunchedEffect(registrationState) {
        when (val state = registrationState) {
            is RegistrationState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                onBackToLogin()
                viewModel.onRegistrationComplete() // Reset state
            }
            is RegistrationState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                viewModel.onRegistrationComplete() // Reset state
            }
            else -> { /* No hacer nada en Idle o Loading */ }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(brush = Brush.verticalGradient(colors = listOf(Color(0xFFFFF9E6), Color(0xFFF8C94E)))),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp).shadow(10.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Crear Cuenta", fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF3D3D3D))
                Spacer(modifier = Modifier.height(24.dp))
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = apellido, onValueChange = { apellido = it }, label = { Text("Apellido") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = direccion, onValueChange = { direccion = it }, label = { Text("Dirección") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo electrónico") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("Confirmar contraseña") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(16.dp))

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = tipo,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tipo de usuario") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        userTypes.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(selectionOption) },
                                onClick = {
                                    tipo = selectionOption
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (tipo == "Vendedor") {
                    OutlinedTextField(value = numeroTelefono, onValueChange = { numeroTelefono = it }, label = { Text("Número de teléfono") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                } else {
                    OutlinedTextField(value = cedula, onValueChange = { cedula = it }, label = { Text("Cédula de ciudadanía") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        if (email.isBlank() || password.isBlank() || nombre.isBlank() || apellido.isBlank() || direccion.isBlank()) {
                            Toast.makeText(context, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (password != confirmPassword) {
                            Toast.makeText(context, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.registerUser(
                            email = email,
                            password = password,
                            nombre = nombre,
                            apellido = apellido,
                            direccion = direccion,
                            tipo = tipo,
                            identificador = if (tipo == "Vendedor") numeroTelefono else cedula
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = registrationState != RegistrationState.Loading, // Deshabilitar mientras carga
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF8C94E))
                ) {
                    Text(text = "Crear cuenta", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
