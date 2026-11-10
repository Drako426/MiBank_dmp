package com.example.mibank_dmp.core.data

import com.example.mibank_dmp.core.model.User
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    fun login(phone: String, pin: String): Result<User>
    fun register(name: String, phone: String, pin: String): Result<User>
    fun currentUser(): StateFlow<User?>
    fun logout()
}
