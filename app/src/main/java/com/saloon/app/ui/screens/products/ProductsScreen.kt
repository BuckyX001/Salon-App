package com.saloon.app.ui.screens.products

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saloon.app.data.db.entities.ProductEntity
import com.saloon.app.ui.theme.SaloonBlue
import com.saloon.app.ui.theme.SaloonBlueDark
import com.saloon.app.ui.theme.SaloonBlueLight
import com.saloon.app.ui.theme.SaloonOrange
import com.saloon.app.ui.theme.SaloonRed
import com.saloon.app.ui.theme.StockCritical
import com.saloon.app.ui.theme.StockLow
import com.saloon.app.ui.theme.StockOk

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsContent(viewModel: ProductsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val expandedCategories = remember { mutableStateMapOf<String, Boolean>() }

    val grouped: Map<String, List<ProductEntity>> = remember(state.products) {
        val categorised = state.products
            .filter { it.category.isNotBlank() }
            .groupBy { it.category }
            .toSortedMap()
        val uncategorised = state.products.filter { it.category.isBlank() }
        if (uncategorised.isEmpty()) categorised
        else linkedMapOf<String, List<ProductEntity>>().apply {
            putAll(categorised)
            put("", uncategorised)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.products.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "No products — tap + to add stock items",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 88.dp, top = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                grouped.forEach { (category, products) ->
                    val isExpanded = expandedCategories[category] ?: true
                    val categoryLabel = category.ifBlank { "Uncategorised" }

                    item(key = "cat_$category") {
                        CategoryHeader(
                            label = categoryLabel,
                            count = products.size,
                            isExpanded = isExpanded,
                            onToggle = {
                                expandedCategories[category] = !isExpanded
                            }
                        )
                    }

                    if (isExpanded) {
                        items(products, key = { it.id }) { product ->
                            AnimatedVisibility(
                                visible = true,
                                enter = expandVertically(spring(Spring.DampingRatioMediumBouncy)),
                                exit = shrinkVertically()
                            ) {
                                ProductCard(
                                    product = product,
                                    onEdit = { viewModel.openEditSheet(product) },
                                    onRestock = { viewModel.openRestockSheet(product.id) },
                                    onUse = { viewModel.openUseSheet(product.id) },
                                    onDelete = { viewModel.requestDelete(product.id) }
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
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = SaloonBlue
        ) {
            Icon(Icons.Default.Add, "Add product", tint = MaterialTheme.colorScheme.onPrimary)
        }
    }

    if (state.isEditSheetOpen) {
        state.editingProduct?.let { product ->
            ModalBottomSheet(
                onDismissRequest = viewModel::closeEditSheet,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                ProductEditSheet(
                    product = product,
                    existingCategories = state.categories,
                    onSave = { name, unit, category, stock, threshold ->
                        viewModel.saveProduct(name, unit, category, stock, threshold)
                    },
                    onDismiss = viewModel::closeEditSheet
                )
            }
        }
    }

    if (state.isRestockSheetOpen) {
        state.restockProductId?.let { productId ->
            val product = state.products.find { it.id == productId }
            product?.let {
                ModalBottomSheet(
                    onDismissRequest = viewModel::closeRestockSheet,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    RestockSheet(
                        product = it,
                        onConfirm = { qty -> viewModel.confirmRestock(qty) },
                        onDismiss = viewModel::closeRestockSheet
                    )
                }
            }
        }
    }

    if (state.isUseSheetOpen) {
        val prodId = state.useProductId
        if (prodId != null) {
            val product = state.products.find { it.id == prodId }
            if (product != null) {
                ModalBottomSheet(
                    onDismissRequest = viewModel::closeUseSheet,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    UseSheet(
                        product = product,
                        onConfirm = { qty -> viewModel.confirmUse(qty) },
                        onDismiss = viewModel::closeUseSheet
                    )
                }
            }
        }
    }

    state.showDeleteDialog?.let {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteDialog,
            title = { Text("Delete Product?") },
            text = { Text("This product will be removed. Past stock records are preserved.") },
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

@Composable
private fun ProductCard(
    product: ProductEntity,
    onEdit: () -> Unit,
    onRestock: () -> Unit,
    onUse: () -> Unit,
    onDelete: () -> Unit
) {
    val stockRatio = if (product.lowStockThreshold > 0)
        product.currentStock / product.lowStockThreshold else 2.0
    val (statusColor, statusLabel) = when {
        product.currentStock <= product.lowStockThreshold -> Pair(StockCritical, "Critical")
        product.currentStock <= product.lowStockThreshold * 1.5 -> Pair(StockLow, "Low")
        else -> Pair(StockOk, "OK")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        product.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Stock: ${"%.1f".format(product.currentStock).removeSuffix(".0")}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                    }
                    Text(
                        "Low-stock at: ${"%.1f".format(product.lowStockThreshold).removeSuffix(".0")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilledTonalButton(
                            onClick = onUse,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(32.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = SaloonOrange.copy(alpha = 0.15f),
                                contentColor = SaloonOrange
                            )
                        ) {
                            Text("Use", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        FilledTonalButton(
                            onClick = onRestock,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(32.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = SaloonBlue.copy(alpha = 0.15f),
                                contentColor = SaloonBlue
                            )
                        ) {
                            Text("Restock", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Edit, "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Delete, "Delete", tint = SaloonRed, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (stockRatio.coerceIn(0.0, 2.0) / 2.0).toFloat() },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.outline,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductEditSheet(
    product: ProductEntity,
    existingCategories: List<String>,
    onSave: (String, String, String, Double, Double) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(product.name) }
    
    var categoryText by remember { mutableStateOf(product.category) }
    var showCategoryDropdown by remember { mutableStateOf(false) }
    var stockText by remember { mutableStateOf(if (product.currentStock == 0.0) "" else product.currentStock.toString().removeSuffix(".0")) }
    var thresholdText by remember { mutableStateOf(if (product.lowStockThreshold == 0.0) "" else product.lowStockThreshold.toString().removeSuffix(".0")) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .navigationBarsPadding()
    ) {
        Text(
            if (product.name.isEmpty()) "Add Product" else "Edit Product",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(20.dp))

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
                label = { Text("e.g. Shampoo, Hair Color…") },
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

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Product Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SaloonBlue)
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = stockText,
            onValueChange = { stockText = it },
            label = { Text("Current Stock") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SaloonBlue)
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = thresholdText,
            onValueChange = { thresholdText = it },
            label = { Text("Low Stock Threshold") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            supportingText = { Text("Alert fires when stock falls to or below this level") },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SaloonBlue)
        )

        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onDismiss, Modifier.weight(1f).height(52.dp)) { Text("Cancel") }
            Button(
                onClick = {
                    onSave(
                        name,
                        "",
                        categoryText,
                        stockText.toDoubleOrNull() ?: 0.0,
                        thresholdText.toDoubleOrNull() ?: 0.0
                    )
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.weight(1f).height(52.dp),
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

@Composable
private fun RestockSheet(
    product: ProductEntity,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var qtyText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .navigationBarsPadding()
    ) {
        Text(
            "Restock: ${product.name}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Current: ${"%.1f".format(product.currentStock).removeSuffix(".0")}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = qtyText,
            onValueChange = { qtyText = it },
            label = { Text("Quantity to Add") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SaloonBlue)
        )

        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onDismiss, Modifier.weight(1f).height(52.dp)) { Text("Cancel") }
            Button(
                onClick = { onConfirm(qtyText.toDoubleOrNull() ?: 0.0) },
                enabled = (qtyText.toDoubleOrNull() ?: 0.0) > 0,
                modifier = Modifier.weight(1f).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaloonBlue)
            ) {
                Icon(Icons.Default.AddCircle, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add Stock", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun UseSheet(
    product: ProductEntity,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var qtyText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .navigationBarsPadding()
    ) {
        Text(
            "Use: ${product.name}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Current: ${"%.1f".format(product.currentStock).removeSuffix(".0")}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = qtyText,
            onValueChange = { qtyText = it },
            label = { Text("Quantity to Deduct") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SaloonOrange)
        )

        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onDismiss, Modifier.weight(1f).height(52.dp)) { Text("Cancel") }
            Button(
                onClick = { onConfirm(qtyText.toDoubleOrNull() ?: 0.0) },
                enabled = (qtyText.toDoubleOrNull() ?: 0.0) > 0,
                modifier = Modifier.weight(1f).height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaloonOrange)
            ) {
                Icon(Icons.Default.RemoveCircle, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Deduct Stock", fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
