
package com.example.mibank.presentation.transfer

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mibank.core.data.AccountRepository
import com.example.mibank.core.data.firebase.FirebaseAccountRepository
import com.example.mibank.core.model.Transaction
import kotlinx.coroutines.launch

class TransferConfirmViewModel : ViewModel() {

    private val accountRepository: AccountRepository = FirebaseAccountRepository

    private val pinLength = 4

    private val enteredPinState = mutableStateOf("")
    private val hasPinErrorState = mutableStateOf(false)
    private val isLoadingState = mutableStateOf(false)
    private val errorMessageState = mutableStateOf("")

    val enteredPin: String
        get() = enteredPinState.value

    val hasPinError: Boolean
        get() = hasPinErrorState.value

    val isLoading: Boolean
        get() = isLoadingState.value

    val errorMessage: String
        get() = errorMessageState.value

    fun addPinDigit(
        digit: String,
        phone: String,
        amount: Long,
        note: String,
        onSuccess: (Transaction) -> Unit
    ) {
        if (digit.length != 1 || !digit.all { it.isDigit() }) return
        if (enteredPin.length >= pinLength || isLoading) return

        enteredPinState.value += digit
        hasPinErrorState.value = false
        errorMessageState.value = ""

        if (enteredPin.length == pinLength) {
            viewModelScope.launch {
                isLoadingState.value = true

                val result = accountRepository.send(
                    toPhone = phone,
                    amount = amount,
                    pin = enteredPin,
                    note = note
                )

                isLoadingState.value = false

                if (result.isSuccess) {
                    onSuccess(result.getOrThrow())
                } else {
                    enteredPinState.value = ""
                    hasPinErrorState.value = true
                    errorMessageState.value =
                        result.exceptionOrNull()?.message ?: "No se pudo realizar la transferencia"
                }
            }
        }
    }

    fun deleteLastPinDigit() {
        if (!isLoading) {
            enteredPinState.value = enteredPin.dropLast(1)
            hasPinErrorState.value = false
            errorMessageState.value = ""
        }
    }
}
