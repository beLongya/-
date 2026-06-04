package com.self.moneybook

import android.app.Application
import com.self.moneybook.data.MoneyBookDatabase

class MoneyBookApp : Application() {
    val database: MoneyBookDatabase by lazy { MoneyBookDatabase.create(this) }
}
