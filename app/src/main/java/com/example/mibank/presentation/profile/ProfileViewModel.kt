package com.example.mibank.presentation.profile

import androidx.lifecycle.ViewModel
import com.example.mibank.core.data.AuthRepository
import com.example.mibank.core.data.FakeRepository
import com.example.mibank.ui.theme.darkThemeState

class ProfileViewModel : ViewModel() {

    private val authRepository: AuthRepository = FakeRepository
    private val currentUser = authRepository.currentUser().value

    val userFullName: String
        get() {
            if (currentUser != null) {
                return currentUser.name
            } else {
                return ""
            }
        }

    val userPhoneNumber: String
        get() {
            if (currentUser != null) {
                return currentUser.phone
            } else {
                return ""
            }
        }

    val userInitial: String
        get() = userFullName.take(1)

    fun changeTheme() {
        darkThemeState.value = !darkThemeState.value
    }

    fun logoutUser() {
        authRepository.logout()
    }
}