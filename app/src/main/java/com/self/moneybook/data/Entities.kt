package com.self.moneybook.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

const val TYPE_INCOME = "income"
const val TYPE_EXPENSE = "expense"

@Entity(
    tableName = "transactions",
    indices = [Index("type"), Index("dateEpochDay"), Index("categoryName")]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val amountCents: Long,
    val categoryName: String,
    val dateEpochDay: Long,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "monthly_plans")
data class MonthlyPlanEntity(
    @PrimaryKey val monthKey: String,
    val expectedIncomeCents: Long = 0,
    val targetSavingsCents: Long = 0
)

@Entity(tableName = "categories", indices = [Index(value = ["name", "type"], unique = true)])
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val color: Long,
    @ColumnInfo(defaultValue = "NULL") val parentName: String? = null
)

data class CategoryTotal(
    val categoryName: String,
    val totalCents: Long
)
