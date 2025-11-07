package com.example.apk_huevos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apk_huevos.FirebaseAuthenticator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class RegistrationState {
    object Idle : RegistrationState()
    object Loading : RegistrationState()
    data class Success(val message: String) : RegistrationState()
    data class Error(val message: String) : RegistrationState()
}

class CreateAccountViewModel : ViewModel() {

    private val _registrationState = MutableStateFlow<RegistrationState>(RegistrationState.Idle)
    val registrationState: StateFlow<RegistrationState> = _registrationState

    fun registerUser(
        email: String,
        password: String,
        nombre: String,
        apellido: String,
        direccion: String,
        tipo: String,
        identificador: String
    ) {
        viewModelScope.launch {
            _registrationState.value = RegistrationState.Loading
            val (success, errorMessage) = FirebaseAuthenticator.registerUser(
                email,
                password,
                nombre,
                apellido,
                direccion,
                tipo,
                identificador
            )
            if (success) {
                _registrationState.value = RegistrationState.Success("¡Usuario registrado exitosamente!")
            } else {
                _registrationState.value = RegistrationState.Error(errorMessage ?: "Error desconocido")
            }
        }
    }

    fun onRegistrationComplete() {
        _registrationState.value = RegistrationState.Idle
    }
}
