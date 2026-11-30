package com.example.mibank.presentation.login

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.mibank.core.util.validarCelular

class LoginViewModel : ViewModel() {

    private val exampleNumber = "3104567821"

    private val phoneNumberState = mutableStateOf("")
    private val hasPhoneErrorState = mutableStateOf(false)

    var phoneNumber: String
        get() = phoneNumberState.value
        set(newPhone) {
            val onlyDigits = newPhone.replace(" ", "")
            if (onlyDigits.length <= 10) {
                phoneNumberState.value = onlyDigits
            }
            hasPhoneErrorState.value = false
        }

    val formattedPhoneNumber: String
        get() = formatPhoneNumber(phoneNumberState.value)

    val hasPhoneError: Boolean
        get() = hasPhoneErrorState.value

    fun fillExampleNumber() {
        phoneNumber = exampleNumber
    }

    fun validatePhoneNumber(): Boolean {
        if (validarCelular(phoneNumber)) {
            hasPhoneErrorState.value = false
            return true
        } else {
            hasPhoneErrorState.value = true
            return false
        }
    }

    private fun formatPhoneNumber(digits: String): String {
        if (digits.length <= 3) {
            return digits
        }
        if (digits.length <= 6) {
            return digits.substring(0, 3) + " " + digits.substring(3)
        }
        return digits.substring(0, 3) + " " + digits.substring(3, 6) + " " + digits.substring(6)
    }
}