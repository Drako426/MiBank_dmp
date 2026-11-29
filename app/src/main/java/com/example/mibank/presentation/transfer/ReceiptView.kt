
package com.example.mibank.presentation.transfer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mibank.core.designsystem.MoneyText
import com.example.mibank.core.model.Transaction

@Composable
fun ReceiptView(
    transaction: Transaction,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "¡Transferencia exitosa!",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Valor enviado")

        MoneyText(amount = transaction.amount)

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Destinatario")
        Text(
            text = transaction.counterpartName,
            style = MaterialTheme.typography.titleMedium
        )

        Text(text = transaction.counterpartPhone)
        if (!transaction.note.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Nota")
            Text(text = transaction.note)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "Número de comprobante")
        Text(text = transaction.id)

        Spacer(modifier = Modifier.height(32.dp))

        androidx.compose.material3.Button(
            onClick = onHomeClick,
            modifier = Modifier
        ) {
            Text(text = "Volver al inicio")
        }
    }
}
