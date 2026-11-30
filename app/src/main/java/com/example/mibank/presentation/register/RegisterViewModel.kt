package com.example.mibank.presentation.register

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mibank.core.data.AuthRepository
import com.example.mibank.core.data.firebase.FirebaseAuthRepository
import com.example.mibank.core.util.validarCelular
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {

    private val authRepository: AuthRepository = FirebaseAuthRepository
    private val pinLength = 4

    private val fullNameState = mutableStateOf("")
    private val phoneNumberState = mutableStateOf("")
    private val enteredPinState = mutableStateOf("")

    private val hasNameErrorState = mutableStateOf(false)
    private val hasPhoneErrorState = mutableStateOf(false)
    private val hasPinErrorState = mutableStateOf(false)
    private val hasRegisterErrorState = mutableStateOf(false)

    var fullName: String
        get() = fullNameState.value
        set(newName) {
            fullNameState.value = newName
            hasNameErrorState.value = false
        }

    var phoneNumber: String
        get() = phoneNumberState.value
        set(newPhone) {
            if (newPhone.length <= 10) {
                phoneNumberState.value = newPhone
            }
            hasPhoneErrorState.value = false
        }

    var enteredPin: String
        get() = enteredPinState.value
        set(newPin) {
            if (newPin.length <= pinLength) {
                enteredPinState.value = newPin
            }
            hasPinErrorState.value = false
        }

    val hasNameError: Boolean
        get() = hasNameErrorState.value

    val hasPhoneError: Boolean
        get() = hasPhoneErrorState.value

    val hasPinError: Boolean
        get() = hasPinErrorState.value

    val hasRegisterError: Boolean
        get() = hasRegisterErrorState.value

    fun registerUser(onRegisterSuccess: () -> Unit) {
        hasNameErrorState.value = fullName.isBlank()
        hasPhoneErrorState.value = !validarCelular(phoneNumber)
        hasPinErrorState.value = enteredPin.length != pinLength

        if (hasNameError || hasPhoneError || hasPinError) return

        viewModelScope.launch {
            val registerResult = authRepository.register(
                fullName.trim(),
                phoneNumber,
                enteredPin
            )
            if (registerResult.isSuccess) {
                onRegisterSuccess()
            } else {
                hasRegisterErrorState.value = true
            }
        }
    }
}
