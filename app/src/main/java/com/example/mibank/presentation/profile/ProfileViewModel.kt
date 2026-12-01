package com.example.mibank.presentation.profile

import androidx.lifecycle.ViewModel
import com.example.mibank.core.data.firebase.FirebaseAuthRepository
import com.example.mibank.core.model.User
import com.example.mibank.ui.theme.darkThemeState
import kotlinx.coroutines.flow.StateFlow

class ProfileViewModel : ViewModel() {

    // Usuario actual como StateFlow: la pantalla lo observa y se actualiza sola
    // cuando el perfil termina de cargar desde Firestore
    val currentUser: StateFlow<User?> = FirebaseAuthRepository.currentUser()

    fun changeTheme() {
        darkThemeState.value = !darkThemeState.value
    }

    fun logoutUser() {
        FirebaseAuthRepository.logout()
    }
}
