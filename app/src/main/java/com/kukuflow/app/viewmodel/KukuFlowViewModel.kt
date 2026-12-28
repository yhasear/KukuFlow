package com.kukuflow.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kukuflow.app.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class KukuUiState(
    val batches: List<Batch> = emptyList(),
    val selectedBatch: Batch? = null,
    val expenses: List<Expense> = emptyList(),
    val sales: List<Sale> = emptyList(),
    val mortalities: List<MortalityLog> = emptyList(),
    val feedLogs: List<FeedLog> = emptyList(),
    val vaccines: List<VaccineTask> = emptyList(),
    val metrics: BatchMetrics? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class KukuFlowViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = KukuFlowDatabase.getInstance(application).dao()

    private val _selectedBatchId = MutableStateFlow<Long?>(null)

    private val allBatches: StateFlow<List<Batch>> = dao.observeAllBatches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val activeBatchFlow: Flow<Batch?> = combine(allBatches, _selectedBatchId) { list, id ->
        list.find { it.id == id } ?: list.firstOrNull { it.isActive } ?: list.firstOrNull()
    }

    val uiState: StateFlow<KukuUiState> = combine(allBatches, activeBatchFlow) { batches, active ->
        batches to active
    }.flatMapLatest { (batches, active) ->
        if (active == null) {
            flowOf(KukuUiState(batches = batches))
        } else {
            combine(
                dao.observeExpenses(active.id),
                dao.observeSales(active.id),
                dao.observeMortality(active.id),
                dao.observeFeedLogs(active.id),
                dao.observeVaccines(active.id)
            ) { expenses, sales, mortalities, feedLogs, vaccines ->
                val metrics = MetricsCalculator.calculate(
                    batch = active,
                    expenses = expenses,
                    sales = sales,
                    mortalities = mortalities,
                    feedLogs = feedLogs
                )
                KukuUiState(
                    batches = batches,
                    selectedBatch = active,
                    expenses = expenses,
                    sales = sales,
                    mortalities = mortalities,
                    feedLogs = feedLogs,
                    vaccines = vaccines,
                    metrics = metrics
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), KukuUiState())

    fun selectBatch(batchId: Long) {
        _selectedBatchId.value = batchId
    }

    fun createBatch(
        name: String,
        breed: String,
        initialCount: Int,
        costPerChick: Double,
        targetDays: Int = 42,
        startDateMillis: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            val batchId = dao.insertBatch(
                Batch(
                    name = name.trim(),
                    breed = breed.trim().ifEmpty { "Cobb 500" },
                    startDateMillis = startDateMillis,
                    targetDays = targetDays,
                    initialCount = initialCount,
                    costPerChick = costPerChick
                )
            )
            if (initialCount > 0 && costPerChick > 0) {
                dao.insertExpense(
                    Expense(
                        batchId = batchId,
                        category = ExpenseCategory.CHICKS,
                        amount = initialCount * costPerChick,
                        quantityLabel = "$initialCount chicks @ ${costPerChick.formatNaira()}",
                        note = "Initial flock purchase",
                        dateMillis = startDateMillis
                    )
                )
            }
            dao.insertVaccines(VaccineTemplates.defaultBroilerSchedule(batchId))
            _selectedBatchId.value = batchId
        }
    }

    fun toggleBatchStatus(batch: Batch) {
        viewModelScope.launch {
            dao.updateBatch(batch.copy(isActive = !batch.isActive))
        }
    }

    fun deleteBatch(batch: Batch) {
        viewModelScope.launch {
            dao.deleteBatch(batch)
            if (_selectedBatchId.value == batch.id) {
                _selectedBatchId.value = null
            }
        }
    }

    fun addExpense(category: ExpenseCategory, amount: Double, quantityLabel: String, note: String) {
        val batchId = uiState.value.selectedBatch?.id ?: return
        viewModelScope.launch {
            dao.insertExpense(
                Expense(
                    batchId = batchId,
                    category = category,
                    amount = amount,
                    quantityLabel = quantityLabel.trim(),
                    note = note.trim()
                )
            )
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { dao.deleteExpense(expense) }
    }

    fun addSale(birdsSold: Int, pricePerBird: Double, buyerName: String, saleType: String, note: String) {
        val batchId = uiState.value.selectedBatch?.id ?: return
        viewModelScope.launch {
            dao.insertSale(
                Sale(
                    batchId = batchId,
                    birdsSold = birdsSold,
                    pricePerBird = pricePerBird,
                    buyerName = buyerName.trim(),
                    saleType = saleType,
                    note = note.trim()
                )
            )
        }
    }

    fun deleteSale(sale: Sale) {
        viewModelScope.launch { dao.deleteSale(sale) }
    }

    fun addMortality(count: Int, reason: String) {
        val batchId = uiState.value.selectedBatch?.id ?: return
        viewModelScope.launch {
            dao.insertMortality(
                MortalityLog(
                    batchId = batchId,
                    count = count,
                    reason = reason.trim().ifEmpty { "Unknown" }
                )
            )
        }
    }

    fun deleteMortality(log: MortalityLog) {
        viewModelScope.launch { dao.deleteMortality(log) }
    }

    fun addFeedLog(
        feedType: FeedType,
        bagsAdded: Double,
        bagsUsed: Double,
        cost: Double = 0.0,
        note: String
    ) {
        val batchId = uiState.value.selectedBatch?.id ?: return
        viewModelScope.launch {
            dao.insertFeedLog(
                FeedLog(
                    batchId = batchId,
                    feedType = feedType,
                    bagsAdded = bagsAdded,
                    bagsUsed = bagsUsed,
                    note = note.trim()
                )
            )
            // Automatically record feed purchase in Expenses
            if (bagsAdded > 0 && cost > 0) {
                dao.insertExpense(
                    Expense(
                        batchId = batchId,
                        category = ExpenseCategory.FEED,
                        amount = cost,
                        quantityLabel = "$bagsAdded bag(s) ${feedType.label}",
                        note = note.trim()
                    )
                )
            }
        }
    }

    fun deleteFeedLog(log: FeedLog) {
        viewModelScope.launch { dao.deleteFeedLog(log) }
    }

    fun addCustomVaccine(
        dayOfLife: Int,
        title: String,
        route: String,
        cost: Double = 0.0,
        markDone: Boolean = false
    ) {
        val batchId = uiState.value.selectedBatch?.id ?: return
        viewModelScope.launch {
            dao.insertVaccines(
                listOf(
                    VaccineTask(
                        batchId = batchId,
                        dayOfLife = dayOfLife.coerceAtLeast(1),
                        title = title.trim(),
                        route = route.trim().ifEmpty { "Drinking water" },
                        isDone = markDone,
                        completedDateMillis = if (markDone) System.currentTimeMillis() else null
                    )
                )
            )
            if (cost > 0) {
                dao.insertExpense(
                    Expense(
                        batchId = batchId,
                        category = ExpenseCategory.MEDS,
                        amount = cost,
                        quantityLabel = "Day $dayOfLife • ${title.trim()}",
                        note = route.trim()
                    )
                )
            }
        }
    }

    fun toggleVaccine(task: VaccineTask, cost: Double = 0.0) {
        viewModelScope.launch {
            val nowDone = !task.isDone
            dao.updateVaccine(
                task.copy(
                    isDone = nowDone,
                    completedDateMillis = if (nowDone) System.currentTimeMillis() else null
                )
            )
            if (nowDone && cost > 0) {
                dao.insertExpense(
                    Expense(
                        batchId = task.batchId,
                        category = ExpenseCategory.MEDS,
                        amount = cost,
                        quantityLabel = "Day ${task.dayOfLife} • ${task.title}",
                        note = task.route
                    )
                )
            }
        }
    }
}
