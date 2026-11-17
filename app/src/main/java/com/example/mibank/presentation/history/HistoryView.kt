package com.example.mibank.presentation.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mibank.core.model.Transaction
import com.example.mibank.core.model.TxType
import com.example.mibank.core.util.formatDate
import com.example.mibank.core.util.toCOP
import com.example.mibank.ui.theme.MiBankTheme

/**
 * Vista principal de Movimientos basada en el Mockup #7.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryView(
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = viewModel(),
    onTransactionClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Movimientos",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Noviembre 2026",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Tarjeta Resumen Gastaste vs Recibiste (Mockup #7)
            SummaryCard(
                totalSpent = uiState.totalSpent,
                totalReceived = uiState.totalReceived
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Filtros (Chips: Todos, Enviados, Recibidos, Pagos)
            FilterChipsRow(
                selectedFilter = uiState.selectedFilter,
                onFilterSelected = { viewModel.onFilterSelected(it) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de Movimientos
            if (uiState.filteredTransactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay movimientos para este filtro",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.filteredTransactions) { tx ->
                        TransactionItemRow(
                            transaction = tx,
                            onClick = { onTransactionClick(tx.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    totalSpent: Long,
    totalReceived: Long
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Gastaste", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Text(
                        text = totalSpent.toCOP(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Recibiste", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Text(
                        text = totalReceived.toCOP(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E7A4F)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Indicadores de categorías del mockup
            CategoryBarItem(label = "Envíos", amount = "$ 45.000", progress = 0.6f)
            CategoryBarItem(label = "Pagos QR", amount = "$ 18.300", progress = 0.3f)
            CategoryBarItem(label = "Recargas", amount = "$ 10.000", progress = 0.15f)
        }
    }
}

@Composable
private fun CategoryBarItem(label: String, amount: String, progress: Float) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
            Text(text = amount, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = Color(0xFFEEEBFB)
        )
    }
}

@Composable
private fun FilterChipsRow(
    selectedFilter: TxFilter,
    onFilterSelected: (TxFilter) -> Unit
) {
    val filters = listOf(
        TxFilter.ALL to "Todos",
        TxFilter.SENT to "Enviados",
        TxFilter.RECEIVED to "Recibidos",
        TxFilter.PAYMENT to "Pagos"
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(filters) { (filter, label) ->
            val isSelected = filter == selectedFilter
            FilterChip(
                selected = isSelected,
                onClick = { onFilterSelected(filter) },
                label = { Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                shape = RoundedCornerShape(20.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
private fun TransactionItemRow(
    transaction: Transaction,
    onClick: () -> Unit
) {
    val isReceived = transaction.type == TxType.RECEIVED
    val iconBgColor = if (isReceived) Color(0xFFE8F5E9) else Color(0xFFEEEBFB)
    val iconTintColor = if (isReceived) Color(0xFF1E7A4F) else MaterialTheme.colorScheme.primary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ícono redondo
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(iconBgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (transaction.type) {
                        TxType.RECEIVED -> Icons.Default.KeyboardArrowDown
                        TxType.SENT -> Icons.Default.KeyboardArrowUp
                        TxType.PAYMENT -> Icons.Default.ShoppingCart
                        TxType.POCKET -> Icons.Default.Call
                    },
                    contentDescription = null,
                    tint = iconTintColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Info principal
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.counterpartName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${if (isReceived) "Recibido" else "Enviado"} · ${formatDate(transaction.dateMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            // Monto
            Text(
                text = "${if (isReceived) "+ " else "- "}${transaction.amount.toCOP()}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isReceived) Color(0xFF1E7A4F) else Color.Black
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryViewPreview() {
    MiBankTheme {
        HistoryView()
    }
}
