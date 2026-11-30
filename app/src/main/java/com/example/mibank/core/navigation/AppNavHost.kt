package com.example.mibank.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mibank.presentation.auth.PinView
import com.example.mibank.presentation.auth.SplashView
import com.example.mibank.presentation.history.HistoryView
import com.example.mibank.presentation.history.TxDetailView
import com.example.mibank.presentation.home.HomeView
import com.example.mibank.presentation.login.LoginView
import com.example.mibank.presentation.profile.ProfileView
import com.example.mibank.presentation.register.RegisterView
import com.example.mibank.presentation.transfer.TransferView

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.SPLASH
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Routes.SPLASH) {
            SplashView(navController = navController)
        }
        composable(Routes.LOGIN) {
            LoginView(navController = navController)
        }
        composable(Routes.REGISTER) {
            RegisterView(navController = navController)
        }
        composable(Routes.PIN) { backStackEntry ->
            PinView(
                phoneNumber = backStackEntry.arguments?.getString("phone") ?: "",
                navController = navController
            )
        }
        composable(Routes.HOME) {
            HomeView()
        }
        composable(Routes.TRANSFER) {
            TransferView()
        }
        composable(Routes.TRANSFER_CONFIRM) {
            PlaceholderScreen("Confirmación de Transferencia")
        }
        composable(Routes.RECEIPT) {
            PlaceholderScreen("Comprobante de Movimiento")
        }
        composable(Routes.HISTORY) {
            HistoryView(
                onTransactionClick = { txId ->
                    navController.navigate("history/$txId")
                }
            )
        }
        composable(Routes.TX_DETAIL) { backStackEntry ->
            val txId = backStackEntry.arguments?.getString("txId") ?: ""
            TxDetailView(
                txId = txId,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Routes.PROFILE) {
            ProfileView(navController = navController)
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
