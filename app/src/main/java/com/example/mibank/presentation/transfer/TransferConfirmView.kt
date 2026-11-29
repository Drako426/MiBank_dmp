
package com.example.mibank.presentation.transfer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mibank.core.designsystem.MoneyText
import com.example.mibank.core.designsystem.PinPad
import com.example.mibank.core.model.Transaction

@Composable
fun TransferConfirmView(
    phone: String,
    amount: Long,
    note: String,
    onTransferSuccess: (Transaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: TransferConfirmViewModel = viewModel()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Confirmar transferencia",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Número de destino",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = phone,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Valor a enviar",
            style = MaterialTheme.typography.titleMedium
        )

        MoneyText(amount = amount)
        if (note.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Nota",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = note,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Ingresa tu PIN de seguridad",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(
                            color = if (index < viewModel.enteredPin.length)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (viewModel.hasPinError) {
            Text(
                text = viewModel.errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (viewModel.isLoading) {
            Text(text = "Procesando transferencia...")
        }

        Spacer(modifier = Modifier.height(24.dp))

        PinPad(
            onDigitClick = { digit ->
                viewModel.addPinDigit(
                    digit = digit,
                    phone = phone,
                    amount = amount,
                    note = note,
                    onSuccess = onTransferSuccess
                )
            },
            onDeleteClick = {
                viewModel.deleteLastPinDigit()
            }
        )
    }
}
