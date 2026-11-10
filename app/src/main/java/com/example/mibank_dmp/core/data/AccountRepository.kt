package com.example.mibank_dmp.core.data

import com.example.mibank_dmp.core.model.Transaction
import kotlinx.coroutines.flow.StateFlow

interface AccountRepository {
    fun balance(): StateFlow<Long>
    fun transactions(): StateFlow<List<Transaction>>
    fun send(toPhone: String, amount: Long, pin: String, note: String? = null): Result<Transaction>
}
