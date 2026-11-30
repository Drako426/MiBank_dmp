package com.example.mibank.presentation.auth

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mibank.core.data.AuthRepository
import com.example.mibank.core.data.firebase.FirebaseAuthRepository
import kotlinx.coroutines.launch

class PinViewModel : ViewModel() {

    private val authRepository: AuthRepository = FirebaseAuthRepository
    private val pinLength = 4

    private val enteredPinState = mutableStateOf("")
    private val hasPinErrorState = mutableStateOf(false)

    val enteredPin: String
        get() = enteredPinState.value

    val hasPinError: Boolean
        get() = hasPinErrorState.value

    fun addPinDigit(pressedDigit: String, phoneNumber: String, onLoginSuccess: () -> Unit) {
        if (enteredPin.length >= pinLength) return

        enteredPinState.value = enteredPin + pressedDigit
        hasPinErrorState.value = false

        if (enteredPin.length == pinLength) {
            viewModelScope.launch {
                val loginResult = authRepository.login(phoneNumber, enteredPin)
                if (loginResult.isSuccess) {
                    onLoginSuccess()
                } else {
                    enteredPinState.value = ""
                    hasPinErrorState.value = true
                }
            }
        }
    }

    fun deleteLastPinDigit() {
        enteredPinState.value = enteredPin.dropLast(1)
        hasPinErrorState.value = false
    }
}
