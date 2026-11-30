package com.example.mibank.presentation.transfer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mibank.core.data.ContactRepository
import com.example.mibank.core.data.firebase.FirebaseContactRepository
import com.example.mibank.core.model.Contact
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransferUiState(
    val contacts: List<Contact> = emptyList(),
    val phone: String = "",
    val amount: String = "",
    val note: String = ""
)

class TransferViewModel(
    private val contactRepository: ContactRepository = FirebaseContactRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransferUiState())
    val uiState: StateFlow<TransferUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loadedContacts = contactRepository.frequentContacts()
            _uiState.update { it.copy(contacts = loadedContacts) }
        }
    }

    fun selectContact(contact: Contact) {
        _uiState.update { it.copy(phone = contact.phone) }
    }

    fun changePhone(phone: String) {
        val cleanPhone = phone.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(phone = cleanPhone) }
    }

    fun changeAmount(amount: String) {
        val cleanAmount = amount.filter { it.isDigit() }
        _uiState.update { it.copy(amount = cleanAmount) }
    }

    fun changeNote(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun canContinue(): Boolean {
        val phone = _uiState.value.phone
        val amount = _uiState.value.amount.toLongOrNull()

        return phone.length == 10 &&
                amount != null &&
                amount > 0
    }
}
