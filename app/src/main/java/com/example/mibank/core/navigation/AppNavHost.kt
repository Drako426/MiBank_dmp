package com.example.mibank.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mibank.core.data.firebase.FirebaseAccountRepository
import com.example.mibank.core.designsystem.MBBottomBar
import com.example.mibank.presentation.auth.PinView
import com.example.mibank.presentation.auth.SplashView
import com.example.mibank.presentation.history.HistoryView
import com.example.mibank.presentation.history.TxDetailView
import com.example.mibank.presentation.home.HomeView
import com.example.mibank.presentation.login.LoginView
import com.example.mibank.presentation.profile.ProfileView
import com.example.mibank.presentation.register.RegisterView
import com.example.mibank.presentation.transfer.ReceiptView
import com.example.mibank.presentation.transfer.TransferConfirmView
import com.example.mibank.presentation.transfer.TransferView

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    // La app arranca en Splash: si ya hay sesión va a Home, si no muestra "Comenzar"
    startDestination: String = Routes.SPLASH
) {
    // Escuchar la entrada actual del BackStack para saber la ruta activa
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Mostrar la barra de navegación inferior solo en las 3 pantallas principales
    val bottomBarRoutes = listOf(Routes.HOME, Routes.HISTORY, Routes.PROFILE)
    val showBottomBar = currentRoute in bottomBarRoutes

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) {
                MBBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Routes.HOME)
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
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
                HomeView(
                    onSendMoneyClick = {
                        navController.navigate(Routes.TRANSFER)
                    },
                    onTransactionClick = { txId ->
                        val route = Routes.TX_DETAIL.replace("{txId}", txId)
                        navController.navigate(route)
                    }
                )
            }
            composable(Routes.TRANSFER) {
                TransferView(
                    onContinueClick = { phone, amount, note ->
                        val route = Routes.TRANSFER_CONFIRM
                            .replace("{phone}", android.net.Uri.encode(phone))
                            .replace("{amount}", amount.toString())
                            .replace("{note}", android.net.Uri.encode(note))

                        navController.navigate(route)
                    }
                )
            }
            composable(Routes.TRANSFER_CONFIRM) { backStackEntry ->
                val phone = backStackEntry.arguments?.getString("phone") ?: ""
                val amount = backStackEntry.arguments?.getString("amount")?.toLongOrNull() ?: 0L
                val note = backStackEntry.arguments?.getString("note") ?: ""
                TransferConfirmView(
                    phone = phone,
                    amount = amount,
                    note = note,
                    onTransferSuccess = { transaction ->
                        val route = Routes.RECEIPT.replace("{txId}", transaction.id)
                        navController.navigate(route)
                    }
                )
            }
            composable(Routes.RECEIPT) { backStackEntry ->
                val txId = backStackEntry.arguments?.getString("txId") ?: ""
                val transactions by FirebaseAccountRepository.transactions().collectAsState()
                val transaction = transactions.find { it.id == txId }

                if (transaction != null) {
                    ReceiptView(
                        transaction = transaction,
                        onHomeClick = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.HOME) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        }
                    )
                } else {
                    // Firestore tarda un instante en traer el movimiento recién creado
                    PlaceholderScreen("Cargando comprobante...")
                }
            }
            composable(Routes.HISTORY) {
                HistoryView(
                    onTransactionClick = { txId ->
                        val route = Routes.TX_DETAIL.replace("{txId}", txId)
                        navController.navigate(route)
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
