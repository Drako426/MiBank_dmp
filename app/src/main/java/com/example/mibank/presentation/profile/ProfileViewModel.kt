package com.example.mibank.presentation.profile

import androidx.lifecycle.ViewModel
import com.example.mibank.core.data.firebase.FirebaseAuthRepository
import com.example.mibank.ui.theme.darkThemeState

class ProfileViewModel : ViewModel() {

    val userFullName: String
        get() = FirebaseAuthRepository.currentUser().value?.name ?: ""

    val userPhoneNumber: String
        get() = FirebaseAuthRepository.currentUser().value?.phone ?: ""

    val userInitial: String
        get() = userFullName.take(1).ifEmpty { "U" }

    fun changeTheme() {
        darkThemeState.value = !darkThemeState.value
    }

    fun logoutUser() {
        FirebaseAuthRepository.logout()
    }
}
