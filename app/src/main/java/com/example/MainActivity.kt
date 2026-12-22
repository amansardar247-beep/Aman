package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CalculatorDatabase
import com.example.data.CalculatorRepository
import com.example.data.ThemeMode
import com.example.data.ThemePreferences
import com.example.ui.CalculatorScreen
import com.example.ui.CalculatorViewModel
import com.example.ui.theme.SmartCalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = CalculatorDatabase.getInstance(applicationContext)
        val repository = CalculatorRepository(database.historyDao())
        val themePreferences = ThemePreferences(applicationContext)
        val factory = CalculatorViewModel.Factory(repository, themePreferences)

        setContent {
            val viewModel: CalculatorViewModel = viewModel(factory = factory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val history by viewModel.history.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (uiState.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                )
            }

            SmartCalculatorTheme(darkTheme = isDark) {
                CalculatorScreen(
                    uiState = uiState,
                    history = history,
                    isDarkTheme = isDark,
                    onDigit = viewModel::onDigit,
                    onDecimal = viewModel::onDecimal,
                    onOperator = viewModel::onOperator,
                    onPercent = viewModel::onPercent,
                    onToggleSign = viewModel::onToggleSign,
                    onBackspace = viewModel::onBackspace,
                    onClear = viewModel::onClear,
                    onEquals = viewModel::onEquals,
                    onReuseHistoryResult = viewModel::onReuseHistoryResult,
                    onReuseHistoryExpression = viewModel::onReuseHistoryExpression,
                    onDeleteHistoryItem = viewModel::onDeleteHistoryItem,
                    onRequestClearHistory = viewModel::onRequestClearHistory,
                    onDismissClearHistoryDialog = viewModel::onDismissClearHistoryDialog,
                    onConfirmClearHistory = viewModel::onConfirmClearHistory,
                    onOpenHistory = viewModel::onOpenHistory,
                    onCloseHistory = viewModel::onCloseHistory,
                    onToggleTheme = { viewModel.onToggleTheme(isDark) },
                )
            }
        }
    }
}
