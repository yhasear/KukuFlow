package com.kukuflow.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kukuflow.app.data.formatNaira
import com.kukuflow.app.ui.components.*
import com.kukuflow.app.ui.theme.*
import com.kukuflow.app.viewmodel.KukuUiState

@Composable
fun HomeScreen(
    uiState: KukuUiState,
    onNavigateToBatches: () -> Unit,
    onNavigateToMoney: () -> Unit,
    onNavigateToCare: () -> Unit
) {
    val batch = uiState.selectedBatch
    val metrics = uiState.metrics

    if (batch == null || metrics == null) {
        EmptyBatchPrompt(onCreateClick = onNavigateToBatches)
        return
    }

    val nextVaccine = uiState.vaccines.firstOrNull { !it.isDone }
    val profitColor = if (metrics.netProfit >= 0) EmeraldProfit else CoralLoss
    val ageProgress = (metrics.ageDays.toFloat() / batch.targetDays.coerceAtLeast(1)).coerceIn(0f, 1f)
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("KukuFlow", color = GoldAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(batch.name, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (batch.isActive) EmeraldProfit.copy(alpha = 0.15f) else ObsidianCard
                ) {
                    Text(
                        text = if (batch.isActive) "Day ${metrics.ageDays} / ${batch.targetDays}" else "Completed",
                        color = if (batch.isActive) EmeraldProfit else TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Active Batch Hero Card
        item {
            ObsidianCard(borderColor = GoldAccent.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Live Birds Left", color = TextMuted, fontSize = 12.sp)
                        Text(
                            "${metrics.liveRemaining}",
                            color = TextPrimary,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text("${batch.breed} • Started ${formatShortDate(batch.startDateMillis)}", color = TextMuted, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        StatBadge("Initial", "${metrics.initialBirds}")
                        Spacer(Modifier.height(6.dp))
                        StatBadge("Sold", "${metrics.totalSold}", GoldAccent)
                        Spacer(Modifier.height(6.dp))
                        StatBadge(
                            "Mortality",
                            "${metrics.totalMortality} (${String.format("%.1f", metrics.mortalityRatePercent)}%)",
                            if (metrics.mortalityRatePercent > 5.0) CoralLoss else TextPrimary
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { ageProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = GoldAccent,
                    trackColor = ObsidianBorder
                )
            }
        }

        // Profit Snapshot Card
        item {
            ObsidianCard {
                Text("Profit Snapshot", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBadge("Total Spent", metrics.totalSpent.formatNaira(), CoralLoss)
                    StatBadge("Total Sales", metrics.totalSales.formatNaira(), EmeraldProfit)
                    StatBadge("Net Profit", metrics.netProfit.formatNaira(), profitColor)
                }
            }
        }

        // Break-Even Per Bird Alert
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = GoldAccent.copy(alpha = 0.12f)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = GoldAccent)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Cost per Bird: ${metrics.costPerLiveBird.formatNaira()}",
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            "Sell above ${metrics.costPerLiveBird.formatNaira()} per bird to make a profit.",
                            color = TextPrimary.copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Next Vaccine Task Strip
        item {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Next Care Task", color = TextMuted, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        if (nextVaccine != null) {
                            Text(
                                "Day ${nextVaccine.dayOfLife}: ${nextVaccine.title}",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(nextVaccine.route, color = TextMuted, fontSize = 12.sp)
                        } else {
                            Text("All scheduled vaccines done!", color = EmeraldProfit, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    TextButton(onClick = onNavigateToCare) {
                        Text("View", color = GoldAccent)
                    }
                }
            }
        }

        // Quick Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onNavigateToMoney,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = Color(0xFF111111)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Log Money", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onNavigateToBatches,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Switch Batch", color = TextPrimary)
                }
            }
        }

        // One-Tap Share Summary
        item {
            OutlinedButton(
                onClick = {
                    val summary = """
                        📊 *KukuFlow Batch Summary*
                        Batch: ${batch.name} (${batch.breed})
                        Age: Day ${metrics.ageDays} of ${batch.targetDays}
                        Live Left: ${metrics.liveRemaining} / ${metrics.initialBirds}
                        Sold: ${metrics.totalSold} | Mortality: ${metrics.totalMortality} (${String.format("%.1f", metrics.mortalityRatePercent)}%)
                        
                        💰 *Financials*
                        Cost per Bird: ${metrics.costPerLiveBird.formatNaira()}
                        Total Spent: ${metrics.totalSpent.formatNaira()}
                        Total Sales: ${metrics.totalSales.formatNaira()}
                        Net Profit: ${metrics.netProfit.formatNaira()}
                    """.trimIndent()
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, summary)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Profit Summary"))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Share Batch Profit Summary", color = GoldAccent, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
