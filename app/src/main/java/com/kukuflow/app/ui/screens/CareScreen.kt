package com.kukuflow.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kukuflow.app.data.FeedType
import com.kukuflow.app.data.VaccineTask
import com.kukuflow.app.ui.components.*
import com.kukuflow.app.ui.theme.*
import com.kukuflow.app.viewmodel.KukuFlowViewModel
import com.kukuflow.app.viewmodel.KukuUiState

@Composable
fun CareScreen(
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

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Vaccines, 1 = Mortality, 2 = Feed
    var showAddVaccineDialog by remember { mutableStateOf(false) }
    var vaccineToComplete by remember { mutableStateOf<VaccineTask?>(null) }
    var showMortalityDialog by remember { mutableStateOf(false) }
    var showFeedDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ObsidianBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        0 -> showAddVaccineDialog = true
                        1 -> showMortalityDialog = true
                        else -> showFeedDialog = true
                    }
                },
                containerColor = when (selectedTab) {
                    0 -> EmeraldProfit
                    1 -> CoralLoss
                    else -> GoldAccent
                },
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
                Text("Care & Daily Logs", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("${batch.name} • Day ${metrics.ageDays}", color = GoldAccent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }

            // Quick Health Snapshot
            item {
                ObsidianCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBadge(
                            "Vaccines Done",
                            "${uiState.vaccines.count { it.isDone }} / ${uiState.vaccines.size}",
                            EmeraldProfit
                        )
                        StatBadge(
                            "Mortality",
                            "${metrics.totalMortality} (${String.format("%.1f", metrics.mortalityRatePercent)}%)",
                            if (metrics.mortalityRatePercent > 5.0) CoralLoss else TextPrimary
                        )
                        StatBadge(
                            "Feed in Stock",
                            "${String.format("%.1f", metrics.feedBagsInStock)} bags",
                            GoldAccent
                        )
                    }
                }
            }

            // Section Toggle Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text("Vaccines") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = { Text("Mortality") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        label = { Text("Feed") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        Text(
                            "Tap a vaccine to mark it done & log its price, or tap + to add a new one.",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    items(uiState.vaccines, key = { it.id }) { task ->
                        val isDueTodayOrOverdue = !task.isDone && metrics.ageDays >= task.dayOfLife
                        ObsidianCard(
                            modifier = Modifier.clickable {
                                if (task.isDone) {
                                    viewModel.toggleVaccine(task)
                                } else {
                                    vaccineToComplete = task
                                }
                            },
                            borderColor = when {
                                task.isDone -> EmeraldProfit.copy(alpha = 0.35f)
                                isDueTodayOrOverdue -> GoldAccent.copy(alpha = 0.7f)
                                else -> ObsidianBorder
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = task.isDone,
                                    onCheckedChange = {
                                        if (task.isDone) {
                                            viewModel.toggleVaccine(task)
                                        } else {
                                            vaccineToComplete = task
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = EmeraldProfit,
                                        checkmarkColor = Color(0xFF0A0B0E),
                                        uncheckedColor = TextMuted
                                    )
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Day ${task.dayOfLife}",
                                            color = if (isDueTodayOrOverdue) GoldAccent else TextMuted,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (isDueTodayOrOverdue) {
                                            Spacer(Modifier.width(6.dp))
                                            Text("• Due", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Text(
                                        text = task.title,
                                        color = if (task.isDone) TextMuted else TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(task.route, color = TextMuted, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (uiState.mortalities.isEmpty()) {
                        item {
                            ObsidianCard {
                                Text("No mortality recorded for this batch.", color = EmeraldProfit, fontWeight = FontWeight.SemiBold)
                                Text("Tap + to log any dead or culled birds.", color = TextMuted, fontSize = 12.sp)
                            }
                        }
                    } else {
                        items(uiState.mortalities, key = { it.id }) { log ->
                            ObsidianCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${log.count} bird${if (log.count > 1) "s" else ""} lost",
                                            color = CoralLoss,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(log.reason, color = TextPrimary, fontSize = 13.sp)
                                        Text(formatShortDate(log.dateMillis), color = TextMuted, fontSize = 11.sp)
                                    }
                                    IconButton(onClick = { viewModel.deleteMortality(log) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    if (uiState.feedLogs.isEmpty()) {
                        item {
                            ObsidianCard {
                                Text("No feed logs yet.", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                Text("Tap + to record feed bags bought (with cost) or used.", color = TextMuted, fontSize = 12.sp)
                            }
                        }
                    } else {
                        items(uiState.feedLogs, key = { it.id }) { log ->
                            val isAdded = log.bagsAdded > 0
                            ObsidianCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${log.feedType.label} Feed",
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        if (log.note.isNotBlank()) {
                                            Text(log.note, color = TextMuted, fontSize = 12.sp)
                                        }
                                        Text(formatShortDate(log.dateMillis), color = TextMuted, fontSize = 11.sp)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = if (isAdded) "+${log.bagsAdded} bag" else "-${log.bagsUsed} bag",
                                            color = if (isAdded) EmeraldProfit else GoldAccent,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        IconButton(onClick = { viewModel.deleteFeedLog(log) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (vaccineToComplete != null) {
        CompleteVaccineDialog(
            task = vaccineToComplete!!,
            onDismiss = { vaccineToComplete = null },
            onConfirm = { cost ->
                viewModel.toggleVaccine(vaccineToComplete!!, cost)
                vaccineToComplete = null
            }
        )
    }

    if (showAddVaccineDialog) {
        AddVaccineDialog(
            defaultDay = metrics.ageDays,
            onDismiss = { showAddVaccineDialog = false },
            onConfirm = { day, title, route, cost, markDone ->
                viewModel.addCustomVaccine(day, title, route, cost, markDone)
                showAddVaccineDialog = false
            }
        )
    }

    if (showMortalityDialog) {
        AddMortalityDialog(
            onDismiss = { showMortalityDialog = false },
            onConfirm = { count, reason ->
                viewModel.addMortality(count, reason)
                showMortalityDialog = false
            }
        )
    }

    if (showFeedDialog) {
        AddFeedDialog(
            onDismiss = { showFeedDialog = false },
            onConfirm = { type, added, used, cost, note ->
                viewModel.addFeedLog(type, added, used, cost, note)
                showFeedDialog = false
            }
        )
    }
}

@Composable
private fun CompleteVaccineDialog(
    task: VaccineTask,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var cost by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Mark Vaccine Done", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Day ${task.dayOfLife}: ${task.title}", color = GoldAccent, fontWeight = FontWeight.SemiBold)
                Text("Enter the amount spent to automatically add it to Expenses (leave blank if already paid).", color = TextMuted, fontSize = 12.sp)
                OutlinedTextField(
                    value = cost,
                    onValueChange = { cost = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Price Paid (₦) — optional") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(cost.toDoubleOrNull() ?: 0.0) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldProfit, contentColor = Color(0xFF0A0B0E)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Done & Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) } }
    )
}

@Composable
private fun AddVaccineDialog(
    defaultDay: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, String, String, Double, Boolean) -> Unit
) {
    var day by remember { mutableStateOf(defaultDay.toString()) }
    var title by remember { mutableStateOf("") }
    var route by remember { mutableStateOf("Drinking water") }
    var cost by remember { mutableStateOf("") }
    var markDone by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Add Vaccine / Med", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Vaccine / Medicine Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = day,
                    onValueChange = { day = it.filter(Char::isDigit) },
                    label = { Text("Day of Life") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = route,
                    onValueChange = { route = it },
                    label = { Text("Method (e.g. Drinking water)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = cost,
                    onValueChange = { cost = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Price Paid (₦) — auto-added to Expenses") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { markDone = !markDone }
                ) {
                    Checkbox(
                        checked = markDone,
                        onCheckedChange = { markDone = it },
                        colors = CheckboxDefaults.colors(checkedColor = EmeraldProfit, checkmarkColor = Color(0xFF0A0B0E))
                    )
                    Text("Mark as already given", color = TextPrimary, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val d = day.toIntOrNull() ?: defaultDay
                    val c = cost.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank()) onConfirm(d, title, route, c, markDone)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldProfit, contentColor = Color(0xFF0A0B0E)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) } }
    )
}

@Composable
private fun AddMortalityDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int, String) -> Unit
) {
    var count by remember { mutableStateOf("1") }
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Log Mortality / Cull", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = count,
                    onValueChange = { count = it.filter(Char::isDigit) },
                    label = { Text("Number of Birds") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason (e.g. Heat stress, Weak, Unknown)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val c = count.toIntOrNull() ?: 0
                    if (c > 0) onConfirm(c, reason)
                },
                colors = ButtonDefaults.buttonColors(containerColor = CoralLoss, contentColor = Color(0xFF0A0B0E)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) } }
    )
}

@Composable
private fun AddFeedDialog(
    onDismiss: () -> Unit,
    onConfirm: (FeedType, Double, Double, Double, String) -> Unit
) {
    var feedType by remember { mutableStateOf(FeedType.STARTER) }
    var isAddingStock by remember { mutableStateOf(true) }
    var bags by remember { mutableStateOf("1") }
    var cost by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Log Feed Bags", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FeedType.entries.forEach { type ->
                        FilterChip(
                            selected = feedType == type,
                            onClick = { feedType = type },
                            label = { Text(type.label, fontSize = 11.sp) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isAddingStock,
                        onClick = { isAddingStock = true },
                        label = { Text("Bought / Added") }
                    )
                    FilterChip(
                        selected = !isAddingStock,
                        onClick = { isAddingStock = false },
                        label = { Text("Used") }
                    )
                }
                OutlinedTextField(
                    value = bags,
                    onValueChange = { bags = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Number of Bags") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                if (isAddingStock) {
                    OutlinedTextField(
                        value = cost,
                        onValueChange = { cost = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Total Cost Paid (₦) — auto-added to Expenses") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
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
                    val b = bags.toDoubleOrNull() ?: 0.0
                    val c = if (isAddingStock) cost.toDoubleOrNull() ?: 0.0 else 0.0
                    if (b > 0) {
                        onConfirm(
                            feedType,
                            if (isAddingStock) b else 0.0,
                            if (!isAddingStock) b else 0.0,
                            c,
                            note
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF111111)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) } }
    )
}
