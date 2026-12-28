package com.kukuflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kukuflow.app.data.ExpenseCategory
import com.kukuflow.app.data.formatNaira
import com.kukuflow.app.ui.components.*
import com.kukuflow.app.ui.theme.*
import com.kukuflow.app.viewmodel.KukuFlowViewModel
import com.kukuflow.app.viewmodel.KukuUiState

@Composable
fun MoneyScreen(
    uiState: KukuUiState,
    viewModel: KukuFlowViewModel,
    onNavigateToBatches: () -> Unit
) {
    val batch = uiState.selectedBatch
    val metrics = uiState.metrics

    if (batch == null || metrics == null) {
        EmptyBatchPrompt(onCreateClick = onNavigateToBatches)
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Expenses, 1 = Sales
    var showExpenseDialog by remember { mutableStateOf(false) }
    var showSaleDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ObsidianBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { if (selectedTab == 0) showExpenseDialog = true else showSaleDialog = true },
                containerColor = if (selectedTab == 0) CoralLoss else EmeraldProfit,
                contentColor = Color(0xFF0A0B0E)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Money & Profit", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(batch.name, color = GoldAccent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }

            // Per-Bird Profit Breakdown Card
            item {
                ObsidianCard(borderColor = GoldAccent.copy(alpha = 0.35f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatBadge("Cost / Live Bird", metrics.costPerLiveBird.formatNaira(), CoralLoss)
                        StatBadge("Avg Sale / Bird", metrics.avgSalePricePerBird.formatNaira(), TextPrimary)
                        StatBadge(
                            "Profit / Sold",
                            metrics.profitPerBirdSold.formatNaira(),
                            if (metrics.profitPerBirdSold >= 0) EmeraldProfit else CoralLoss
                        )
                    }
                    if (metrics.totalSpent > 0 && metrics.spendByCategory.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        Text("Spend Breakdown", color = TextMuted, fontSize = 11.sp)
                        Spacer(Modifier.height(6.dp))
                        metrics.spendByCategory.entries.sortedByDescending { it.value }.forEach { (cat, amt) ->
                            val share = (amt / metrics.totalSpent).toFloat().coerceIn(0f, 1f)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(cat.label, color = TextPrimary, fontSize = 12.sp)
                                Text("${amt.formatNaira()} (${(share * 100).toInt()}%)", color = TextMuted, fontSize = 12.sp)
                            }
                            LinearProgressIndicator(
                                progress = { share },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = GoldAccent,
                                trackColor = ObsidianBorder
                            )
                        }
                    }
                }
            }

            // Toggle Tabs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text("Expenses (${metrics.totalSpent.formatNaira()})") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = { Text("Sales (${metrics.totalSales.formatNaira()})") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (selectedTab == 0) {
                items(uiState.expenses, key = { it.id }) { exp ->
                    ObsidianCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exp.category.label, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (exp.quantityLabel.isNotBlank() || exp.note.isNotBlank()) {
                                    Text(
                                        listOf(exp.quantityLabel, exp.note).filter { it.isNotBlank() }.joinToString(" • "),
                                        color = TextMuted,
                                        fontSize = 12.sp
                                    )
                                }
                                Text(formatShortDate(exp.dateMillis), color = TextMuted, fontSize = 11.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(exp.amount.formatNaira(), color = CoralLoss, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                IconButton(onClick = { viewModel.deleteExpense(exp) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            } else {
                items(uiState.sales, key = { it.id }) { sale ->
                    ObsidianCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${sale.birdsSold} birds @ ${sale.pricePerBird.formatNaira()}",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    listOf(sale.saleType, sale.buyerName).filter { it.isNotBlank() }.joinToString(" • "),
                                    color = TextMuted,
                                    fontSize = 12.sp
                                )
                                Text(formatShortDate(sale.dateMillis), color = TextMuted, fontSize = 11.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(sale.totalAmount.formatNaira(), color = EmeraldProfit, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                IconButton(onClick = { viewModel.deleteSale(sale) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExpenseDialog) {
        AddExpenseDialog(
            onDismiss = { showExpenseDialog = false },
            onConfirm = { cat, amt, qty, note ->
                viewModel.addExpense(cat, amt, qty, note)
                showExpenseDialog = false
            }
        )
    }

    if (showSaleDialog) {
        AddSaleDialog(
            onDismiss = { showSaleDialog = false },
            onConfirm = { count, price, buyer, type, note ->
                viewModel.addSale(count, price, buyer, type, note)
                showSaleDialog = false
            }
        )
    }
}

@Composable
private fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onConfirm: (ExpenseCategory, Double, String, String) -> Unit
) {
    var category by remember { mutableStateOf(ExpenseCategory.FEED) }
    var expanded by remember { mutableStateOf(false) }
    var amount by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Add Expense", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(category.label, color = GoldAccent)
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        ExpenseCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.label) },
                                onClick = {
                                    category = cat
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount (₦)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = qty,
                    onValueChange = { qty = it },
                    label = { Text("Quantity (e.g. 2 bags Starter)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amount.toDoubleOrNull() ?: 0.0
                    if (amt > 0) onConfirm(category, amt, qty, note)
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF111111))
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) } }
    )
}

@Composable
private fun AddSaleDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int, Double, String, String, String) -> Unit
) {
    var birds by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var buyer by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Live") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Log Sale", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = birds,
                    onValueChange = { birds = it.filter(Char::isDigit) },
                    label = { Text("Birds Sold") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Price per Bird (₦)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == "Live", onClick = { type = "Live" }, label = { Text("Live") })
                    FilterChip(selected = type == "Dressed", onClick = { type = "Dressed" }, label = { Text("Dressed") })
                }
                OutlinedTextField(
                    value = buyer,
                    onValueChange = { buyer = it },
                    label = { Text("Buyer Name (optional)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val b = birds.toIntOrNull() ?: 0
                    val p = price.toDoubleOrNull() ?: 0.0
                    if (b > 0 && p > 0) onConfirm(b, p, buyer, type, note)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldProfit, contentColor = Color(0xFF0A0B0E))
            ) {
                Text("Save Sale", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) } }
    )
}
