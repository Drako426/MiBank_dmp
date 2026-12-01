package com.example.mibank.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.mibank.R
import com.example.mibank.core.designsystem.MBButton
import com.example.mibank.core.navigation.Routes
import com.example.mibank.ui.theme.MiBankTheme
import com.google.firebase.auth.FirebaseAuth

@Composable
fun SplashView(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(id = R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(32.dp))

        MBButton(
            text = stringResource(id = R.string.auth_start),
            onClick = {
                // Al tocar "Comenzar": si ya hay sesión va a Home, si no al Login
                if (FirebaseAuth.getInstance().currentUser != null) {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                } else {
                    navController.navigate(Routes.LOGIN)
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashViewPreview() {
    MiBankTheme {
        SplashView(navController = rememberNavController())
    }
}
