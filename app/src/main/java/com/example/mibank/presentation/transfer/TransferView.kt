
package com.example.mibank.presentation.transfer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.tooling.preview.Preview
import com.example.mibank.core.model.Contact
import com.example.mibank.ui.theme.MiBankTheme

@Composable
fun TransferView(
    onContinueClick: (String, Long, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: TransferViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Enviar dinero",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Contactos frecuentes",
            style = MaterialTheme.typography.titleMedium
        )

        LazyColumn(
            modifier = Modifier.height(150.dp)
        ) {
            items(uiState.contacts) { contact ->
                TextButton(
                    onClick = {
                        viewModel.selectContact(contact)
                    }
                ) {
                    Text("${contact.name} - ${contact.phone}")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.phone,
            onValueChange = {
                viewModel.changePhone(it)
            },
            label = { Text("Número de teléfono") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.amount,
            onValueChange = {
                viewModel.changeAmount(it)
            },
            label = { Text("Valor a enviar (COP)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.note,
            onValueChange = {
                viewModel.changeNote(it)
            },
            label = { Text("Nota (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val phone = uiState.phone
                val amount = uiState.amount.toLongOrNull()

                if (viewModel.canContinue() && amount != null) {
                    onContinueClick(phone, amount, uiState.note)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = viewModel.canContinue()
        ) {
            Text("Continuar")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TransferViewPreview() {
    MiBankTheme {
        TransferView(
            onContinueClick = { _, _, _ -> }
        )
    }
}
