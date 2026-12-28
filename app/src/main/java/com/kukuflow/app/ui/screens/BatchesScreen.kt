package com.kukuflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kukuflow.app.data.Batch
import com.kukuflow.app.data.formatNaira
import com.kukuflow.app.ui.components.ObsidianCard
import com.kukuflow.app.ui.components.formatShortDate
import com.kukuflow.app.ui.theme.*
import com.kukuflow.app.viewmodel.KukuFlowViewModel
import com.kukuflow.app.viewmodel.KukuUiState

@Composable
fun BatchesScreen(uiState: KukuUiState, viewModel: KukuFlowViewModel) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ObsidianBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = GoldAccent,
                contentColor = Color(0xFF111111)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "New Batch")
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
                Text("Broiler Batches", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Tap a batch to view its profit and daily logs.", color = TextMuted, fontSize = 13.sp)
            }

            items(uiState.batches, key = { it.id }) { batch ->
                val isSelected = uiState.selectedBatch?.id == batch.id
                BatchItemCard(
                    batch = batch,
                    isSelected = isSelected,
                    onSelect = { viewModel.selectBatch(batch.id) },
                    onToggleStatus = { viewModel.toggleBatchStatus(batch) },
                    onDelete = { viewModel.deleteBatch(batch) }
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateBatchDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, breed, count, cost, days ->
                viewModel.createBatch(name, breed, count, cost, days)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun BatchItemCard(
    batch: Batch,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onToggleStatus: () -> Unit,
    onDelete: () -> Unit
) {
    ObsidianCard(
        modifier = Modifier.clickable { onSelect() },
        borderColor = if (isSelected) GoldAccent else ObsidianBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(batch.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (isSelected) {
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "${batch.initialCount} birds • ${batch.breed} • Started ${formatShortDate(batch.startDateMillis)}",
                    color = TextMuted,
                    fontSize = 12.sp
                )
                Text(
                    "Chick cost: ${batch.costPerChick.formatNaira()}/bird",
                    color = GoldAccent,
                    fontSize = 12.sp
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = CoralLoss.copy(alpha = 0.8f))
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (batch.isActive) "Active Cycle" else "Completed (History)",
                color = if (batch.isActive) EmeraldProfit else TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            TextButton(onClick = onToggleStatus) {
                Text(if (batch.isActive) "Mark Complete" else "Reopen", color = GoldAccent, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CreateBatchDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, breed: String, count: Int, cost: Double, days: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("Cobb 500") }
    var count by remember { mutableStateOf("100") }
    var cost by remember { mutableStateOf("1200") }
    var days by remember { mutableStateOf("42") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("New Broiler Batch", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Batch Name (e.g. Dec Batch A)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = breed,
                    onValueChange = { breed = it },
                    label = { Text("Breed") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = count,
                    onValueChange = { count = it.filter(Char::isDigit) },
                    label = { Text("Number of Day-Old Chicks") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = cost,
                    onValueChange = { cost = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Cost per Chick (₦)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = days,
                    onValueChange = { days = it.filter(Char::isDigit) },
                    label = { Text("Target Days (default 42)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val c = count.toIntOrNull() ?: 0
                    val p = cost.toDoubleOrNull() ?: 0.0
                    val d = days.toIntOrNull() ?: 42
                    if (name.isNotBlank() && c > 0) {
                        onConfirm(name, breed, c, p, d)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF111111)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Create", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        }
    )
}
