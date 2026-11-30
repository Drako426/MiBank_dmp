
package com.example.mibank.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mibank.core.data.firebase.FirebaseAccountRepository
import com.example.mibank.core.data.firebase.FirebaseAuthRepository
import com.example.mibank.core.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val balance: Long = 0L,
    val userName: String = "",
    val isLoading: Boolean = false,
    val phone: String = "",
    val transactions: List<Transaction> = emptyList(),
    val isBalanceVisible: Boolean = true
)

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            FirebaseAuthRepository.currentUser().collect { user ->
                _uiState.value = _uiState.value.copy(
                    userName = user?.name ?: "",
                    phone = user?.phone ?: ""
                )
            }
        }

        viewModelScope.launch {
            FirebaseAccountRepository.balance().collect { balance ->
                _uiState.value = _uiState.value.copy(
                    balance = balance
                )
            }
        }

        viewModelScope.launch {
            FirebaseAccountRepository.transactions().collect { transactions ->
                _uiState.value = _uiState.value.copy(
                    transactions = transactions
                )
            }
        }
    }

    fun changeBalanceVisibility() {
        _uiState.value = _uiState.value.copy(
            isBalanceVisible = !_uiState.value.isBalanceVisible
        )
    }
}
