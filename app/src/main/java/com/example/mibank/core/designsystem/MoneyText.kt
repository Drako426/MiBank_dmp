package com.example.mibank.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.example.mibank.core.util.toCOP

/**
 * Componente sencillo para mostrar saldos o montos formateados en COP.
 */
@Composable
fun MoneyText(
    amount: Long,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium,
    color: Color = Color.Unspecified
) {
    Text(
        text = amount.toCOP(),
        style = style,
        color = color,
        modifier = modifier
    )
}
