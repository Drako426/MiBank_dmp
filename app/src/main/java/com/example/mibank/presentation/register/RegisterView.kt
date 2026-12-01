package com.example.mibank.presentation.register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.mibank.R
import com.example.mibank.core.designsystem.MBButton
import com.example.mibank.core.designsystem.MBTextField
import com.example.mibank.core.navigation.Routes
import com.example.mibank.ui.theme.MiBankTheme
@Composable
fun RegisterView(
    navController: NavController,
    viewModel: RegisterViewModel = viewModel()
) {
    val fullName = viewModel.fullName
    val phoneNumber = viewModel.phoneNumber
    val enteredPin = viewModel.enteredPin
    val hasNameError = viewModel.hasNameError
    val hasPhoneError = viewModel.hasPhoneError
    val hasPinError = viewModel.hasPinError
    val hasRegisterError = viewModel.hasRegisterError

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(id = R.string.screen_register),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(12.dp))
        MBTextField(
            value = fullName,
            onValueChange = { typedName -> viewModel.fullName = typedName },            label = stringResource(id = R.string.auth_name_label),
            isError = hasNameError,
            errorMessage = stringResource(id = R.string.auth_error_name)
        )
        MBTextField(
            value = phoneNumber,
            onValueChange = { typedPhone -> viewModel.phoneNumber = typedPhone },            label = stringResource(id = R.string.auth_phone_label),
            isError = hasPhoneError,
            errorMessage = stringResource(id = R.string.auth_error_phone),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        MBTextField(
            value = enteredPin,
            onValueChange = { typedPin -> viewModel.enteredPin = typedPin },            label = stringResource(id = R.string.auth_pin_label),
            isError = hasPinError,
            errorMessage = stringResource(id = R.string.auth_error_pin),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = PasswordVisualTransformation()
        )
        if (hasRegisterError) {
            Text(
                text = stringResource(id = R.string.auth_error_register),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        MBButton(
            text = stringResource(id = R.string.auth_register_button),
            onClick = {
                viewModel.registerUser {
                    navController.navigate(Routes.HOME) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        )
        TextButton(onClick = { navController.popBackStack() }) {
            Text(text = stringResource(id = R.string.auth_have_account))
        }
    }
}
@Preview(showBackground = true)
@Composable
fun RegisterViewPreview() {
    MiBankTheme {
        RegisterView(navController = rememberNavController())
    }
}