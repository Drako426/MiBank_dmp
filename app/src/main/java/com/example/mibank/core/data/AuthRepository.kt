package com.example.mibank.core.data

import com.example.mibank.core.model.User
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    fun login(phone: String, pin: String): Result<User>
    fun register(name: String, phone: String, pin: String): Result<User>
    fun currentUser(): StateFlow<User?>
    fun logout()
}
