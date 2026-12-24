package com.expensemanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.expensemanager.ui.nav.AppRoot
import com.expensemanager.ui.theme.ExpenseManagerTheme
import com.expensemanager.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ExpenseApp
        setContent {
            val vm: AppViewModel = viewModel(factory = AppViewModel.Factory(app))
            val dark by vm.darkTheme.collectAsStateWithLifecycle()
            val amoled by vm.amoled.collectAsStateWithLifecycle()
            ExpenseManagerTheme(darkTheme = dark, amoled = amoled) {
                AppRoot(vm)
            }
        }
    }
}