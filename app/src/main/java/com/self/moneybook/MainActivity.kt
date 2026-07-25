package com.self.moneybook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MoneyBookTheme {
                val app = application as MoneyBookApp
                val vm: MoneyBookViewModel = viewModel(
                    factory = MoneyBookViewModel.factory(app.database.dao())
                )
                MoneyBookAppScreen(vm)
            }
        }
    }
}
