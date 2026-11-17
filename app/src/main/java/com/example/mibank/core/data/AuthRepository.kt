package com.example.mibank.core.data

import com.example.mibank.core.model.User
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    suspend fun login(phone: String, pin: String): Result<User>
    suspend fun register(name: String, phone: String, pin: String): Result<User>
    fun currentUser(): StateFlow<User?>
    fun logout()
}
