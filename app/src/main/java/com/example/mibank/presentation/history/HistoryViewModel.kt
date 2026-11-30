package com.example.mibank.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mibank.core.data.AccountRepository
import com.example.mibank.core.data.firebase.FirebaseAccountRepository
import com.example.mibank.core.model.Transaction
import com.example.mibank.core.model.TxType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Filtros disponibles en la pantalla de Movimientos.
 */
enum class TxFilter {
    ALL, SENT, RECEIVED, PAYMENT
}

/**
 * Estado UI de la pantalla de Movimientos.
 */
data class HistoryUiState(
    val selectedFilter: TxFilter = TxFilter.ALL,
    val allTransactions: List<Transaction> = emptyList(),
    val filteredTransactions: List<Transaction> = emptyList(),
    val totalSpent: Long = 0L,
    val totalReceived: Long = 0L
)

/**
 * ViewModel para gestionar el historial con Firebase.
 */
class HistoryViewModel(
    private val repository: AccountRepository = FirebaseAccountRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadTransactions()
    }

    private fun loadTransactions() {
        viewModelScope.launch {
            repository.transactions().collect { list ->
                val spent = list.filter { it.type == TxType.SENT || it.type == TxType.PAYMENT }.sumOf { it.amount }
                val received = list.filter { it.type == TxType.RECEIVED }.sumOf { it.amount }

                _uiState.update { currentState ->
                    currentState.copy(
                        allTransactions = list,
                        totalSpent = spent,
                        totalReceived = received,
                        filteredTransactions = applyFilter(list, currentState.selectedFilter)
                    )
                }
            }
        }
    }

    fun onFilterSelected(filter: TxFilter) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedFilter = filter,
                filteredTransactions = applyFilter(currentState.allTransactions, filter)
            )
        }
    }

    private fun applyFilter(list: List<Transaction>, filter: TxFilter): List<Transaction> {
        return when (filter) {
            TxFilter.ALL -> list
            TxFilter.SENT -> list.filter { it.type == TxType.SENT }
            TxFilter.RECEIVED -> list.filter { it.type == TxType.RECEIVED }
            TxFilter.PAYMENT -> list.filter { it.type == TxType.PAYMENT || it.type == TxType.POCKET }
        }
    }
}
