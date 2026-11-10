package com.example.mibank_dmp.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mibank_dmp.presentation.history.HistoryView
import com.example.mibank_dmp.presentation.home.HomeView
import com.example.mibank_dmp.presentation.login.LoginView
import com.example.mibank_dmp.presentation.profile.ProfileView
import com.example.mibank_dmp.presentation.register.RegisterView
import com.example.mibank_dmp.presentation.transfer.TransferView

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.LOGIN
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Routes.LOGIN) {
            LoginView()
        }
        composable(Routes.REGISTER) {
            RegisterView()
        }
        composable(Routes.HOME) {
            HomeView()
        }
        composable(Routes.TRANSFER) {
            TransferView()
        }
        composable(Routes.HISTORY) {
            HistoryView()
        }
        composable(Routes.PROFILE) {
            ProfileView()
        }
    }
}
