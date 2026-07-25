package com.self.moneybook.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MoneyBookDao {
    @Query("SELECT * FROM transactions WHERE dateEpochDay BETWEEN :start AND :end ORDER BY dateEpochDay DESC, createdAtMillis DESC")
    fun observeTransactionsForMonth(start: Long, end: Long): Flow<List<TransactionEntity>>

    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM monthly_plans WHERE monthKey = :monthKey LIMIT 1")
    fun observeMonthlyPlan(monthKey: String): Flow<MonthlyPlanEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMonthlyPlan(plan: MonthlyPlanEntity)

    @Query("SELECT * FROM categories ORDER BY type, parentName, id")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun categoryCount(): Int

    @Query("SELECT COUNT(*) FROM categories WHERE parentName IS NOT NULL")
    suspend fun childCategoryCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: CategoryEntity)

    @Query(
        "DELETE FROM categories " +
            "WHERE id = :id OR (type = :type AND parentName = :name)"
    )
    suspend fun deleteCategoryFamily(id: Long, type: String, name: String)
}
