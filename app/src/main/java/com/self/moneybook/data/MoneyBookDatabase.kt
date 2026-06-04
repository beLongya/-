package com.self.moneybook.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TransactionEntity::class, MonthlyPlanEntity::class, CategoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MoneyBookDatabase : RoomDatabase() {
    abstract fun dao(): MoneyBookDao

    companion object {
        fun create(context: Context): MoneyBookDatabase {
            return Room.databaseBuilder(context, MoneyBookDatabase::class.java, "money_book.db")
                .build()
        }

        fun defaultCategories(): List<CategoryEntity> = listOf(
            CategoryEntity(name = "餐饮", type = TYPE_EXPENSE, color = 0xFFE76F51),
            CategoryEntity(name = "交通", type = TYPE_EXPENSE, color = 0xFF2A9D8F),
            CategoryEntity(name = "购物", type = TYPE_EXPENSE, color = 0xFFE9C46A),
            CategoryEntity(name = "住房", type = TYPE_EXPENSE, color = 0xFF457B9D),
            CategoryEntity(name = "娱乐", type = TYPE_EXPENSE, color = 0xFF9B5DE5),
            CategoryEntity(name = "学习", type = TYPE_EXPENSE, color = 0xFF00A6FB),
            CategoryEntity(name = "医疗", type = TYPE_EXPENSE, color = 0xFFEF476F),
            CategoryEntity(name = "人情", type = TYPE_EXPENSE, color = 0xFFF4A261),
            CategoryEntity(name = "其他", type = TYPE_EXPENSE, color = 0xFF6C757D),
            CategoryEntity(name = "工资", type = TYPE_INCOME, color = 0xFF1D5C63),
            CategoryEntity(name = "兼职", type = TYPE_INCOME, color = 0xFF2D6A4F),
            CategoryEntity(name = "奖金", type = TYPE_INCOME, color = 0xFFFFB703),
            CategoryEntity(name = "理财", type = TYPE_INCOME, color = 0xFF118AB2),
            CategoryEntity(name = "其他", type = TYPE_INCOME, color = 0xFF6C757D)
        )
    }
}
