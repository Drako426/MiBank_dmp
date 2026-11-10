package com.example.mibank_dmp.presentation.transfer

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TransferUiState(
    val destinationPhone: String = "",
    val amountText: String = "",
    val note: String = "",
    val isLoading: Boolean = false
)

class TransferViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(TransferUiState())
    val uiState: StateFlow<TransferUiState> = _uiState.asStateFlow()
}
