package com.kukuflow.app.data

import java.text.NumberFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

data class BatchMetrics(
    val ageDays: Int,
    val initialBirds: Int,
    val totalMortality: Int,
    val totalSold: Int,
    val liveRemaining: Int,
    val mortalityRatePercent: Double,
    val totalSpent: Double,
    val totalSales: Double,
    val netProfit: Double,
    val costPerLiveBird: Double,
    val costPerInitialBird: Double,
    val avgSalePricePerBird: Double,
    val profitPerBirdSold: Double,
    val feedBagsInStock: Double,
    val spendByCategory: Map<ExpenseCategory, Double>
)

object MetricsCalculator {
    fun calculate(
        batch: Batch,
        expenses: List<Expense>,
        sales: List<Sale>,
        mortalities: List<MortalityLog>,
        feedLogs: List<FeedLog>,
        nowMillis: Long = System.currentTimeMillis()
    ): BatchMetrics {
        val diffMillis = (nowMillis - batch.startDateMillis).coerceAtLeast(0L)
        val ageDays = (TimeUnit.MILLISECONDS.toDays(diffMillis).toInt() + 1).coerceAtLeast(1)

        val totalMortality = mortalities.sumOf { it.count }
        val totalSold = sales.sumOf { it.birdsSold }
        val liveRemaining = (batch.initialCount - totalMortality - totalSold).coerceAtLeast(0)
        val mortalityRate = if (batch.initialCount > 0) {
            (totalMortality.toDouble() / batch.initialCount) * 100.0
        } else 0.0

        val totalSpent = expenses.sumOf { it.amount }
        val totalSales = sales.sumOf { it.totalAmount }
        val netProfit = totalSales - totalSpent

        // Surviving flock absorbs total batch cost
        val survivingDenominator = (batch.initialCount - totalMortality).coerceAtLeast(1)
        val costPerLiveBird = totalSpent / survivingDenominator
        val costPerInitialBird = if (batch.initialCount > 0) totalSpent / batch.initialCount else 0.0

        val avgSalePrice = if (totalSold > 0) totalSales / totalSold else 0.0
        val profitPerSold = if (totalSold > 0) avgSalePrice - costPerLiveBird else 0.0

        val feedStock = feedLogs.sumOf { it.bagsAdded - it.bagsUsed }.coerceAtLeast(0.0)
        val spendByCategory = expenses.groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }

        return BatchMetrics(
            ageDays = ageDays,
            initialBirds = batch.initialCount,
            totalMortality = totalMortality,
            totalSold = totalSold,
            liveRemaining = liveRemaining,
            mortalityRatePercent = mortalityRate,
            totalSpent = totalSpent,
            totalSales = totalSales,
            netProfit = netProfit,
            costPerLiveBird = costPerLiveBird,
            costPerInitialBird = costPerInitialBird,
            avgSalePricePerBird = avgSalePrice,
            profitPerBirdSold = profitPerSold,
            feedBagsInStock = feedStock,
            spendByCategory = spendByCategory
        )
    }
}

fun Double.formatNaira(): String {
    val nf = NumberFormat.getNumberInstance(Locale("en", "NG")).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }
    return if (this < 0) "-₦${nf.format(-this)}" else "₦${nf.format(this)}"
}
