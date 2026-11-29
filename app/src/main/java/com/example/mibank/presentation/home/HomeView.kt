package com.example.mibank.presentation.home
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mibank.core.designsystem.MoneyText
import com.example.mibank.ui.theme.MiBankTheme
import androidx.compose.material3.TextButton
import com.example.mibank.core.designsystem.MBButton
@Composable
fun HomeView(
    onSendMoneyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: HomeViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Hola, ${uiState.userName}",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Saldo disponible",
            style = MaterialTheme.typography.titleMedium
        )
        if (uiState.isBalanceVisible) {
            MoneyText(
                amount = uiState.balance
            )
        } else {
            Text(text = "••••••")
        }
        TextButton(
            onClick = {
                viewModel.changeBalanceVisibility()
            }
        ) {
            Text(
                text = if (uiState.isBalanceVisible) "Ocultar saldo" else "Mostrar saldo"
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        MBButton(
            text = "Enviar dinero",
            onClick = onSendMoneyClick
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Movimientos recientes",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(12.dp))
        if (uiState.transactions.isEmpty()) {
            Text(text = "Todavía no tienes movimientos")
        } else {
            uiState.transactions.take(4).forEach { transaction ->
                Text(
                    text = transaction.counterpartName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = transaction.counterpartPhone,
                    style = MaterialTheme.typography.bodySmall
                )
                MoneyText(
                    amount = transaction.amount
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
    @Preview(showBackground = true)
    @Composable
    fun HomeViewPreview() {
        MiBankTheme {
            HomeView(
                onSendMoneyClick = {}
            )
        }
    }
