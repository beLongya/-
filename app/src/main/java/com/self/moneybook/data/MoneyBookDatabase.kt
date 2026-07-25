package com.self.moneybook.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TransactionEntity::class, MonthlyPlanEntity::class, CategoryEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MoneyBookDatabase : RoomDatabase() {
    abstract fun dao(): MoneyBookDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE categories ADD COLUMN parentName TEXT DEFAULT NULL")
            }
        }

        fun create(context: Context): MoneyBookDatabase =
            Room.databaseBuilder(context, MoneyBookDatabase::class.java, "money_book.db")
                .addMigrations(MIGRATION_1_2)
                .build()

        fun defaultCategories(): List<CategoryEntity> = buildList {
            fun root(name: String, type: String, color: Long) {
                add(CategoryEntity(name = name, type = type, color = color))
            }

            fun child(name: String, parent: String, type: String, color: Long) {
                add(CategoryEntity(name = name, type = type, color = color, parentName = parent))
            }

            root("餐饮", TYPE_EXPENSE, 0xFFFF625B)
            child("早餐", "餐饮", TYPE_EXPENSE, 0xFFFF7B72)
            child("午餐", "餐饮", TYPE_EXPENSE, 0xFFFF625B)
            child("晚餐", "餐饮", TYPE_EXPENSE, 0xFFE94B45)
            child("饮品零食", "餐饮", TYPE_EXPENSE, 0xFFFF9A76)

            root("交通", TYPE_EXPENSE, 0xFF138F83)
            child("公交地铁", "交通", TYPE_EXPENSE, 0xFF16A394)
            child("打车", "交通", TYPE_EXPENSE, 0xFF0D7F76)
            child("共享单车", "交通", TYPE_EXPENSE, 0xFF54B8A9)
            child("长途出行", "交通", TYPE_EXPENSE, 0xFF0F6E68)

            root("购物", TYPE_EXPENSE, 0xFFFFB000)
            child("日用品", "购物", TYPE_EXPENSE, 0xFFFFB000)
            child("服饰鞋包", "购物", TYPE_EXPENSE, 0xFFF59B00)
            child("数码电子", "购物", TYPE_EXPENSE, 0xFFE58B00)
            child("美妆护肤", "购物", TYPE_EXPENSE, 0xFFFFC247)

            root("住房", TYPE_EXPENSE, 0xFF3478C7)
            child("房租", "住房", TYPE_EXPENSE, 0xFF3478C7)
            child("水电燃气", "住房", TYPE_EXPENSE, 0xFF4D8FD8)
            child("话费网费", "住房", TYPE_EXPENSE, 0xFF6BA3E1)
            child("家居维修", "住房", TYPE_EXPENSE, 0xFF2366B2)

            root("娱乐", TYPE_EXPENSE, 0xFF7B61C9)
            child("游戏", "娱乐", TYPE_EXPENSE, 0xFF7B61C9)
            child("影音会员", "娱乐", TYPE_EXPENSE, 0xFF917AD6)
            child("聚会", "娱乐", TYPE_EXPENSE, 0xFFA48FDE)
            child("演出电影", "娱乐", TYPE_EXPENSE, 0xFF6750B5)

            root("学习", TYPE_EXPENSE, 0xFF2D7DE0)
            child("教材资料", "学习", TYPE_EXPENSE, 0xFF2D7DE0)
            child("课程培训", "学习", TYPE_EXPENSE, 0xFF4A90E8)
            child("考试报名", "学习", TYPE_EXPENSE, 0xFF1F6CC7)
            child("文具", "学习", TYPE_EXPENSE, 0xFF72A8E9)

            root("医疗", TYPE_EXPENSE, 0xFFE84A6A)
            child("药品", "医疗", TYPE_EXPENSE, 0xFFE84A6A)
            child("门诊", "医疗", TYPE_EXPENSE, 0xFFF06B85)
            child("体检", "医疗", TYPE_EXPENSE, 0xFFD83B5B)
            child("保险", "医疗", TYPE_EXPENSE, 0xFFC92B4B)

            root("人情", TYPE_EXPENSE, 0xFFF38B4A)
            child("礼物", "人情", TYPE_EXPENSE, 0xFFF38B4A)
            child("红包", "人情", TYPE_EXPENSE, 0xFFE97836)
            child("请客", "人情", TYPE_EXPENSE, 0xFFFFA36C)

            root("旅行", TYPE_EXPENSE, 0xFF00A3A3)
            child("旅行住宿", "旅行", TYPE_EXPENSE, 0xFF00A3A3)
            child("景点门票", "旅行", TYPE_EXPENSE, 0xFF22B5B5)
            child("旅行交通", "旅行", TYPE_EXPENSE, 0xFF008C8C)
            child("旅行餐饮", "旅行", TYPE_EXPENSE, 0xFF49C2C2)

            root("其他", TYPE_EXPENSE, 0xFF66727A)
            child("宠物", "其他", TYPE_EXPENSE, 0xFF7B878E)
            child("捐赠", "其他", TYPE_EXPENSE, 0xFF8A959B)
            child("未分类", "其他", TYPE_EXPENSE, 0xFF66727A)

            root("工资", TYPE_INCOME, 0xFF08A45B)
            child("基本工资", "工资", TYPE_INCOME, 0xFF08A45B)
            child("津贴补助", "工资", TYPE_INCOME, 0xFF2CB874)

            root("生活费", TYPE_INCOME, 0xFF1E9B74)
            child("家庭转账", "生活费", TYPE_INCOME, 0xFF1E9B74)
            child("校园补助", "生活费", TYPE_INCOME, 0xFF46B493)

            root("兼职", TYPE_INCOME, 0xFF147D64)
            child("校内兼职", "兼职", TYPE_INCOME, 0xFF147D64)
            child("校外兼职", "兼职", TYPE_INCOME, 0xFF36977F)

            root("奖金", TYPE_INCOME, 0xFFFFB000)
            child("奖学金", "奖金", TYPE_INCOME, 0xFFFFB000)
            child("竞赛奖金", "奖金", TYPE_INCOME, 0xFFF39B00)

            root("理财", TYPE_INCOME, 0xFF2680D9)
            child("利息", "理财", TYPE_INCOME, 0xFF2680D9)
            child("投资收益", "理财", TYPE_INCOME, 0xFF4A96E3)

            root("其他收入", TYPE_INCOME, 0xFF66727A)
            child("报销退款", "其他收入", TYPE_INCOME, 0xFF66727A)
            child("红包收入", "其他收入", TYPE_INCOME, 0xFF7B878E)
            child("闲置出售", "其他收入", TYPE_INCOME, 0xFF8A959B)
        }
    }
}
