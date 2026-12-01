package com.example.mibank.core.designsystem

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.mibank.core.navigation.Routes

// Modelo simple para las opciones de la barra de navegación inferior
private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

/**
 * Barra de navegación inferior (estilo Nequi) con opciones: Inicio, Movimientos y Perfil.
 */
@Composable
fun MBBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        BottomNavItem(
            route = Routes.HOME,
            label = "Inicio",
            icon = Icons.Default.Home
        ),
        BottomNavItem(
            route = Routes.HISTORY,
            label = "Movimientos",
            icon = Icons.AutoMirrored.Filled.ReceiptLong
        ),
        BottomNavItem(
            route = Routes.PROFILE,
            label = "Perfil",
            icon = Icons.Default.Person
        )
    )

    NavigationBar(
        modifier = modifier
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(text = item.label)
                }
            )
        }
    }
}
