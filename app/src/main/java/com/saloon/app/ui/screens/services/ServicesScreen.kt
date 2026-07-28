package com.saloon.app.ui.screens.services

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saloon.app.data.db.entities.ProductEntity
import com.saloon.app.data.db.entities.ServiceProductCrossRef
import com.saloon.app.data.db.entities.ServiceTypeEntity
import com.saloon.app.ui.theme.SaloonCyan
import com.saloon.app.ui.theme.SaloonBlue
import com.saloon.app.ui.theme.SaloonBlueDark
import com.saloon.app.ui.theme.SaloonBlueLight
import com.saloon.app.ui.theme.SaloonRed

// ─────────────────────────────────────────────────────────────────────────────
//  Root composable
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesContent(viewModel: ServicesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Which category headers are currently expanded (default: all expanded)
    val expandedCategories = remember { mutableStateMapOf<String, Boolean>() }

    // Group services: categorised groups + uncategorised at the end
    val grouped: Map<String, List<ServiceTypeEntity>> = remember(state.services) {
        val categorised = state.services
            .filter { it.category.isNotBlank() }
            .groupBy { it.category }
            .toSortedMap()
        val uncategorised = state.services.filter { it.category.isBlank() }
        if (uncategorised.isEmpty()) categorised
        else linkedMapOf<String, List<ServiceTypeEntity>>().apply {
            putAll(categorised)
            put("", uncategorised)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.services.isEmpty()) {
            EmptyServicesPlaceholder()
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 88.dp, top = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                grouped.forEach { (category, services) ->
                    val isExpanded = expandedCategories[category] ?: true
                    val categoryLabel = category.ifBlank { "Uncategorised" }

                    item(key = "cat_$category") {
                        CategoryHeader(
                            label = categoryLabel,
                            count = services.size,
                            isExpanded = isExpanded,
                            onToggle = {
                                expandedCategories[category] = !isExpanded
                            }
                        )
                    }

                    if (isExpanded) {
                        items(services, key = { it.id }) { service ->
                            AnimatedVisibility(
                                visible = true,
                                enter = expandVertically(spring(Spring.DampingRatioMediumBouncy)),
                                exit = shrinkVertically()
                            ) {
                                ServiceCard(
                                    service = service,
                                    onEdit = { viewModel.openEditSheet(service) },
                                    onToggleActive = { viewModel.toggleActive(service) },
                                    onDelete = { viewModel.requestDelete(service.id) }
                                )
                            }
                        }
                    }

                    item(key = "spacer_$category") {
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = viewModel::openAddSheet,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = SaloonBlue
        ) {
            Icon(Icons.Default.Add, "Add service", tint = Color.White)
        }
    }

    // Edit / Add sheet
    if (state.isSheetOpen) {
        state.editingService?.let { service ->
            ModalBottomSheet(
                onDismissRequest = viewModel::closeSheet,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                ServiceEditSheet(
                    service = service,
                    existingProductRefs = state.editingProductRefs,
                    allProducts = state.allProducts,
                    existingCategories = state.categories,
                    onSave = { name, price, category, refs ->
                        viewModel.saveService(name, price, category, refs)
                    },
                    onDismiss = viewModel::closeSheet
                )
            }
        }
    }

    // Delete confirmation
    state.showDeleteDialog?.let {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteDialog,
            title = { Text("Delete Service?") },
            text = { Text("This service will be hidden. Past transactions are preserved.") },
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

// ─────────────────────────────────────────────────────────────────────────────
//  Empty state
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun EmptyServicesPlaceholder() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(SaloonBlue.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.ContentCut,
                    contentDescription = null,
                    tint = SaloonBlue,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "No services yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Tap + to add your first service",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Category header row
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CategoryHeader(
    label: String,
    count: Int,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Gradient pill
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(listOf(SaloonBlue, SaloonBlueDark)),
                    RoundedCornerShape(50)
                )
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 13.sp
            )
        }
        Spacer(Modifier.width(8.dp))
        // Count badge
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelSmall,
                color = SaloonBlueLight,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.weight(1f))
        Icon(
            if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (isExpanded) "Collapse" else "Expand",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Service card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ServiceCard(
    service: ServiceTypeEntity,
    onEdit: () -> Unit,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .animateContentSize(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Leading accent bar
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (service.isActive) SaloonBlue else MaterialTheme.colorScheme.outline)
            )
            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        service.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!service.isActive) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        ) {
                            Text(
                                "Inactive",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "LKR ${service.priceRupees}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SaloonCyan,
                    fontWeight = FontWeight.Bold
                )
            }

            // Action buttons
            IconButton(onClick = onToggleActive, modifier = Modifier.size(40.dp)) {
                Icon(
                    if (service.isActive) Icons.Default.ToggleOn else Icons.Default.ToggleOff,
                    contentDescription = if (service.isActive) "Deactivate" else "Activate",
                    tint = if (service.isActive) SaloonBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
                Icon(
                    Icons.Default.Edit,
                    "Edit",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                Icon(
                    Icons.Default.Delete,
                    "Delete",
                    tint = SaloonRed,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
//  Edit / Add sheet
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceEditSheet(
    service: ServiceTypeEntity,
    existingProductRefs: List<com.saloon.app.data.db.entities.ServiceProductRef>,
    allProducts: List<ProductEntity>,
    existingCategories: List<String>,
    onSave: (String, Long, String, List<ServiceProductCrossRef>) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(service.name) }
    var priceText by remember { mutableStateOf(if (service.priceRupees == 0L) "" else service.priceRupees.toString()) }
    var categoryText by remember { mutableStateOf(service.category) }
    var showCategoryDropdown by remember { mutableStateOf(false) }

    val isEditing = service.id.isNotEmpty() && service.name.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .navigationBarsPadding()
    ) {
        // Sheet title
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SaloonBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isEditing) Icons.Default.Edit else Icons.Default.Add,
                    contentDescription = null,
                    tint = SaloonBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                if (isEditing) "Edit Service" else "Add Service",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(24.dp))

        // ── Category field with suggestion dropdown ──────────────────────────
        Text(
            "Category",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))

        ExposedDropdownMenuBox(
            expanded = showCategoryDropdown && existingCategories.isNotEmpty(),
            onExpandedChange = { showCategoryDropdown = it }
        ) {
            OutlinedTextField(
                value = categoryText,
                onValueChange = { categoryText = it },
                label = { Text("e.g. Hair, Skin, Beard…") },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryEditable),
                singleLine = true,
                trailingIcon = {
                    if (existingCategories.isNotEmpty()) {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCategoryDropdown)
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaloonBlue,
                    focusedLabelColor = SaloonBlue
                )
            )
            if (existingCategories.isNotEmpty()) {
                ExposedDropdownMenu(
                    expanded = showCategoryDropdown,
                    onDismissRequest = { showCategoryDropdown = false }
                ) {
                    existingCategories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                categoryText = cat
                                showCategoryDropdown = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Service name ────────────────────────────────────────────────────
        Text(
            "Service Name",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("e.g. Hair Cut, Shave…") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaloonBlue,
                focusedLabelColor = SaloonBlue
            )
        )
        Spacer(Modifier.height(16.dp))

        // ── Price ───────────────────────────────────────────────────────────
        Text(
            "Price",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = priceText,
            onValueChange = { priceText = it.filter { c -> c.isDigit() } },
            label = { Text("Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            prefix = { Text("LKR ") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SaloonBlue,
                focusedLabelColor = SaloonBlue
            )
        )



        Spacer(Modifier.height(28.dp))

        // ── Action buttons ──────────────────────────────────────────────────
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) { Text("Cancel") }

            Button(
                onClick = {
                    val price = priceText.toLongOrNull() ?: 0L
                    onSave(name, price, categoryText, emptyList())
                },
                enabled = name.isNotBlank() && (priceText.toLongOrNull() ?: 0L) > 0,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaloonBlue)
            ) {
                Icon(Icons.Default.Save, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save", fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
