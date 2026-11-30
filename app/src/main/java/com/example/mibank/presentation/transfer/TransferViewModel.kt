
package com.example.mibank.presentation.transfer

import androidx.lifecycle.ViewModel
import com.example.mibank.core.data.FakeRepository
import com.example.mibank.core.model.Contact
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TransferUiState(
    val contacts: List<Contact> = emptyList(),
    val phone: String = "",
    val amount: String = "",
    val note: String = ""
)

class TransferViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TransferUiState())
    val uiState: StateFlow<TransferUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = _uiState.value.copy(
            contacts = FakeRepository.frequentContacts()
        )
    }
    fun selectContact(contact: Contact) {
        _uiState.value = _uiState.value.copy(
            phone = contact.phone
        )
    }

    fun changePhone(phone: String) {
        val cleanPhone = phone.filter { it.isDigit() }.take(10)

        _uiState.value = _uiState.value.copy(
            phone = cleanPhone
        )
    }
    fun changeAmount(amount: String) {
        val cleanAmount = amount.filter { it.isDigit() }

        _uiState.value = _uiState.value.copy(
            amount = cleanAmount
        )
    }

    fun changeNote(note: String) {
        _uiState.value = _uiState.value.copy(
            note = note
        )
    }
    fun canContinue(): Boolean {
        val phone = _uiState.value.phone
        val amount = _uiState.value.amount.toLongOrNull()

        return phone.length == 10 &&
                amount != null &&
                amount > 0
    }
}
