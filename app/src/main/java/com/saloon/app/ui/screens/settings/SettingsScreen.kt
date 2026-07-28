package com.saloon.app.ui.screens.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saloon.app.ui.theme.SaloonBlue
import com.saloon.app.ui.theme.StockCritical
import com.saloon.app.ui.theme.StockOk

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAboutDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        // ── Security ──────────────────────────────────────────────────────
        SettingsSectionCard(title = "Security") {
            SettingsRow(
                icon = Icons.Default.Lock,
                title = "Change PIN",
                subtitle = "Update your 4-digit unlock PIN",
                onClick = viewModel::openPinChangeSheet
            )
        }

        // ── Notifications ─────────────────────────────────────────────────
        SettingsSectionCard(title = "Notifications") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Notifications,
                    null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Low-Stock Alerts", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Notify when product stock falls to threshold",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = state.lowStockNotificationsEnabled,
                    onCheckedChange = viewModel::toggleLowStockNotifications,
                    colors = SwitchDefaults.colors(checkedThumbColor = SaloonBlue, checkedTrackColor = SaloonBlue.copy(alpha = 0.4f))
                )
            }
        }


        // ── Appearance ────────────────────────────────────────────────────
        SettingsSectionCard(title = "Appearance") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Palette, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Theme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        when (state.themeMode) {
                            1 -> "Light"
                            2 -> "Dark"
                            else -> "System Default"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                var expanded by remember { mutableStateOf(false) }
                Box {
                    TextButton(onClick = { expanded = true }) {
                        Text("Change")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        DropdownMenuItem(
                            text = { Text("System Default") },
                            onClick = { viewModel.setThemeMode(0); expanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Light") },
                            onClick = { viewModel.setThemeMode(1); expanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Dark") },
                            onClick = { viewModel.setThemeMode(2); expanded = false }
                        )
                    }
                }
            }
        }

        // ── About ─────────────────────────────────────────────────────────
        SettingsSectionCard(title = "About") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Saloon Manager", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Version 1.0",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            SettingsRow(
                icon = Icons.Default.Person,
                title = "About Developer",
                subtitle = "Info & Contact",
                onClick = { showAboutDialog = true }
            )
        }

        Spacer(Modifier.height(80.dp))
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "About the Developer",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Designed & Developed by BuckY_X",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "App Version: 1.0.0",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:hirunethkushara24757@gmail.com")
                            putExtra(Intent.EXTRA_SUBJECT, "Saloon Manager Support")
                        }
                        context.startActivity(intent)
                        showAboutDialog = false
                    }
                ) {
                    Text("Contact Support", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // Change PIN sheet
    if (state.isPinChangeSheetOpen) {
        ModalBottomSheet(
            onDismissRequest = viewModel::closePinChangeSheet,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            ChangePinSheet(
                step = state.changePinStep,
                entry = state.changePinEntry,
                error = state.changePinError,
                onDigit = viewModel::onChangePinDigit,
                onBackspace = viewModel::onChangePinBackspace,
                onDismiss = viewModel::closePinChangeSheet
            )
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Text(
            title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ChangePinSheet(
    step: ChangePinStep,
    entry: String,
    error: String?,
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    onDismiss: () -> Unit
) {
    val title = when (step) {
        ChangePinStep.VERIFY_OLD -> "Enter current PIN"
        ChangePinStep.ENTER_NEW -> "Enter new PIN"
        ChangePinStep.CONFIRM_NEW -> "Confirm new PIN"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 36.dp, vertical = 20.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))

        // Dot indicators
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            repeat(4) { i ->
                val filled = i < entry.length
                Surface(
                    modifier = Modifier.size(16.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                    color = if (filled) SaloonBlue else MaterialTheme.colorScheme.outline
                ) {}
            }
        }

        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(28.dp))

        // Mini numpad
        val rows = listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9), listOf(0))
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { key ->
                    TextButton(
                        onClick = { onDigit(key) },
                        modifier = Modifier.size(64.dp)
                    ) {
                        Text("$key", style = MaterialTheme.typography.titleLarge)
                    }
                }
                if (row.size == 1) {
                    TextButton(onClick = onBackspace, modifier = Modifier.size(64.dp)) {
                        Icon(Icons.Default.Backspace, null)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }

        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onDismiss) { Text("Cancel") }
        Spacer(Modifier.height(8.dp))
    }
}
