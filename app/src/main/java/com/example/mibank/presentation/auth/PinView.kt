package com.example.mibank.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.mibank.R
import com.example.mibank.core.designsystem.PinPad
import com.example.mibank.core.navigation.Routes
import com.example.mibank.ui.theme.MiBankTheme
@Composable
fun PinView(
    phoneNumber: String,
    navController: NavController,
    viewModel: PinViewModel = viewModel()
) {
    val enteredPin = viewModel.enteredPin
    val hasPinError = viewModel.hasPinError

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(id = R.string.auth_pin_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(id = R.string.auth_pin_phone, phoneNumber),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ShowPinDot(isFilled = enteredPin.length > 0)
            ShowPinDot(isFilled = enteredPin.length > 1)
            ShowPinDot(isFilled = enteredPin.length > 2)
            ShowPinDot(isFilled = enteredPin.length > 3)
        }
        Spacer(Modifier.height(12.dp))
        if (hasPinError) {
            Text(
                text = stringResource(id = R.string.auth_error_login),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(24.dp))
        PinPad(
            onDigitClick = { pressedDigit ->
                viewModel.addPinDigit(pressedDigit, phoneNumber) {
                    // Al entrar, se borran splash/login/pin para que "atrás" no regrese ahí
                    navController.navigate(Routes.HOME) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            },
            onDeleteClick = { viewModel.deleteLastPinDigit() }
        )
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = { navController.popBackStack() }) {
            Text(text = stringResource(id = R.string.auth_back))
        }
    }
}
@Composable
fun ShowPinDot(isFilled: Boolean) {
    Box(
        modifier = Modifier
            .size(16.dp)
            .background(
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape
            )
    ) {
        if (isFilled) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
            )
        }
    }
}
@Preview(showBackground = true)
@Composable
fun PinViewPreview() {
    MiBankTheme {
        PinView(phoneNumber = "3104567821", navController = rememberNavController())
    }
}