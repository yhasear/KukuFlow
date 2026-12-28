package com.kukuflow.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class ExpenseCategory(val label: String) {
    CHICKS("Day-Old Chicks"),
    FEED("Feed"),
    MEDS("Vaccines & Meds"),
    BEDDING("Wood Shavings"),
    HEAT_POWER("Heat / Charcoal / Power"),
    LABOR("Labor"),
    OTHER("Other")
}

enum class FeedType(val label: String) {
    STARTER("Starter"),
    GROWER("Grower"),
    FINISHER("Finisher")
}

@Entity(tableName = "batches")
data class Batch(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val breed: String = "Cobb 500",
    val startDateMillis: Long,
    val targetDays: Int = 42,
    val initialCount: Int,
    val costPerChick: Double,
    val isActive: Boolean = true,
    val notes: String = ""
)

@Entity(
    tableName = "expenses",
    foreignKeys = [ForeignKey(
        entity = Batch::class,
        parentColumns = ["id"],
        childColumns = ["batchId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("batchId")]
)
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val batchId: Long,
    val category: ExpenseCategory,
    val amount: Double,
    val quantityLabel: String = "",
    val note: String = "",
    val dateMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "sales",
    foreignKeys = [ForeignKey(
        entity = Batch::class,
        parentColumns = ["id"],
        childColumns = ["batchId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("batchId")]
)
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val batchId: Long,
    val birdsSold: Int,
    val pricePerBird: Double,
    val buyerName: String = "",
    val saleType: String = "Live",
    val note: String = "",
    val dateMillis: Long = System.currentTimeMillis()
) {
    val totalAmount: Double get() = birdsSold * pricePerBird
}

@Entity(
    tableName = "mortality_logs",
    foreignKeys = [ForeignKey(
        entity = Batch::class,
        parentColumns = ["id"],
        childColumns = ["batchId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("batchId")]
)
data class MortalityLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val batchId: Long,
    val count: Int,
    val reason: String = "Unknown",
    val dateMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "feed_logs",
    foreignKeys = [ForeignKey(
        entity = Batch::class,
        parentColumns = ["id"],
        childColumns = ["batchId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("batchId")]
)
data class FeedLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val batchId: Long,
    val feedType: FeedType,
    val bagsAdded: Double = 0.0,
    val bagsUsed: Double = 0.0,
    val note: String = "",
    val dateMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "vaccine_tasks",
    foreignKeys = [ForeignKey(
        entity = Batch::class,
        parentColumns = ["id"],
        childColumns = ["batchId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("batchId")]
)
data class VaccineTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val batchId: Long,
    val dayOfLife: Int,
    val title: String,
    val route: String,
    val isDone: Boolean = false,
    val completedDateMillis: Long? = null
)
