package com.example.mibank.presentation.profile

import androidx.lifecycle.ViewModel
import com.example.mibank.core.data.AuthRepository
import com.example.mibank.core.data.firebase.FirebaseAuthRepository
import com.example.mibank.ui.theme.darkThemeState

class ProfileViewModel : ViewModel() {

    private val authRepository: AuthRepository = FirebaseAuthRepository

    val userFullName: String
        get() = authRepository.currentUser().value?.name ?: ""

    val userPhoneNumber: String
        get() = authRepository.currentUser().value?.phone ?: ""

    val userInitial: String
        get() = userFullName.take(1).ifEmpty { "U" }

    fun changeTheme() {
        darkThemeState.value = !darkThemeState.value
    }

    fun logoutUser() {
        authRepository.logout()
    }
}
