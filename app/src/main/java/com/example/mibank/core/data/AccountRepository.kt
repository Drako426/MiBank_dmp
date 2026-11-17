package com.example.mibank.core.data

import com.example.mibank.core.model.Transaction
import kotlinx.coroutines.flow.StateFlow

interface AccountRepository {
    fun balance(): StateFlow<Long>
    fun transactions(): StateFlow<List<Transaction>>
    suspend fun send(toPhone: String, amount: Long, pin: String, note: String? = null): Result<Transaction>
}
