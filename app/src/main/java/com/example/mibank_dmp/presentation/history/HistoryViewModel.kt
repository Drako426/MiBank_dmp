package com.example.mibank_dmp.presentation.history

import androidx.lifecycle.ViewModel
import com.example.mibank_dmp.core.model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class HistoryUiState(
    val transactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = false
)

class HistoryViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()
}
