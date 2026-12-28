package com.kukuflow.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface KukuFlowDao {

    // Batches
    @Query("SELECT * FROM batches ORDER BY isActive DESC, startDateMillis DESC")
    fun observeAllBatches(): Flow<List<Batch>>

    @Query("SELECT * FROM batches WHERE id = :batchId")
    fun observeBatch(batchId: Long): Flow<Batch?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: Batch): Long

    @Update
    suspend fun updateBatch(batch: Batch)

    @Delete
    suspend fun deleteBatch(batch: Batch)

    // Expenses
    @Query("SELECT * FROM expenses WHERE batchId = :batchId ORDER BY dateMillis DESC")
    fun observeExpenses(batchId: Long): Flow<List<Expense>>

    @Insert
    suspend fun insertExpense(expense: Expense)

    @Delete
    suspend fun deleteExpense(expense: Expense)

    // Sales
    @Query("SELECT * FROM sales WHERE batchId = :batchId ORDER BY dateMillis DESC")
    fun observeSales(batchId: Long): Flow<List<Sale>>

    @Insert
    suspend fun insertSale(sale: Sale)

    @Delete
    suspend fun deleteSale(sale: Sale)

    // Mortality
    @Query("SELECT * FROM mortality_logs WHERE batchId = :batchId ORDER BY dateMillis DESC")
    fun observeMortality(batchId: Long): Flow<List<MortalityLog>>

    @Insert
    suspend fun insertMortality(log: MortalityLog)

    @Delete
    suspend fun deleteMortality(log: MortalityLog)

    // Feed
    @Query("SELECT * FROM feed_logs WHERE batchId = :batchId ORDER BY dateMillis DESC")
    fun observeFeedLogs(batchId: Long): Flow<List<FeedLog>>

    @Insert
    suspend fun insertFeedLog(log: FeedLog)

    @Delete
    suspend fun deleteFeedLog(log: FeedLog)

    // Vaccines
    @Query("SELECT * FROM vaccine_tasks WHERE batchId = :batchId ORDER BY dayOfLife ASC")
    fun observeVaccines(batchId: Long): Flow<List<VaccineTask>>

    @Insert
    suspend fun insertVaccines(tasks: List<VaccineTask>)

    @Update
    suspend fun updateVaccine(task: VaccineTask)
}
