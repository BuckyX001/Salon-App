package com.saloon.app.ui.screens.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saloon.app.data.db.entities.ServiceTypeEntity
import com.saloon.app.data.db.entities.TransactionEntity
import com.saloon.app.ui.theme.SaloonCyan
import com.saloon.app.ui.theme.SaloonRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: HistoryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    if (state.groupedTransactions.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "No transactions yet",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // ── Summary bar ──────────────────────────────────────────────
            item(key = "summary_bar") {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${state.totalCount} check-ins",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "Total: LKR ${state.totalEarnings}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            state.groupedTransactions.forEach { (dateLabel, transactions) ->
                item(key = "header_$dateLabel") {
                    Text(
                        dateLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
                items(transactions, key = { it.id }) { tx ->
                    TransactionRow(
                        transaction = tx,
                        timeFormatter = timeFormatter,
                        onEdit = { viewModel.openEditSheet(tx) },
                        onDelete = { viewModel.requestDelete(tx.id) }
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    // Edit sheet
    if (state.isEditSheetOpen) {
        state.editingTransaction?.let { tx ->
            ModalBottomSheet(
                onDismissRequest = viewModel::closeEditSheet,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                EditTransactionSheet(
                    transaction = tx,
                    availableServices = state.availableServices,
                    onChangeService = { newId -> viewModel.changeService(tx.id, newId) },
                    onDelete = { viewModel.requestDelete(tx.id) },
                    onDismiss = viewModel::closeEditSheet
                )
            }
        }
    }

    // Delete confirm
    state.showDeleteDialog?.let { _ ->
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteDialog,
            title = { Text("Delete Transaction?") },
            text = { Text("This check-in will be removed and its stock deductions reversed.") },
            confirmButton = {
                TextButton(
                    onClick = viewModel::confirmDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDeleteDialog) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TransactionRow(
    transaction: TransactionEntity,
    timeFormatter: SimpleDateFormat,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    transaction.serviceTypeName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    timeFormatter.format(Date(transaction.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                "LKR ${transaction.priceCharged}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = SaloonCyan
            )
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Edit, "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Delete, "Delete", tint = SaloonRed, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun EditTransactionSheet(
    transaction: TransactionEntity,
    availableServices: List<ServiceTypeEntity>,
    onChangeService: (String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedServiceId by remember { mutableStateOf(transaction.serviceTypeId) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .navigationBarsPadding()
    ) {
        Text(
            "Edit Check-In",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Original: ${transaction.serviceTypeName} — LKR ${transaction.priceCharged}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))

        Text("Change service to:", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(10.dp))

        availableServices.forEach { service ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedServiceId == service.id,
                    onClick = { selectedServiceId = service.id }
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(service.name, style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    "LKR ${service.priceRupees}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = SaloonCyan
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Action buttons
        Button(
            onClick = { onChangeService(selectedServiceId) },
            enabled = selectedServiceId != transaction.serviceTypeId,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Save Change", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = SaloonRed),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, SaloonRed
            )
        ) {
            Icon(Icons.Default.Delete, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Delete Check-In", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
    }
}
