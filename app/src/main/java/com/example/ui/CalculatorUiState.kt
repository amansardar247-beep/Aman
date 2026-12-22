package com.example.ui

import com.example.data.ThemeMode

enum class UiErrorType {
    DIVIDE_BY_ZERO,
    INVALID_EXPRESSION,
    INCOMPLETE_EXPRESSION,
    NUMBER_TOO_LARGE,
    DIGIT_LIMIT_REACHED,
}

data class CalculatorUiState(
    val rawExpression: String = "",
    val formattedExpression: String = "0",
    val previewResult: String? = null,
    val previousExpression: String? = null,
    val activeTrailingOperator: Char? = null,
    val isResultShown: Boolean = false,
    val error: UiErrorType? = null,
    val errorShakeCounter: Int = 0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showHistorySheet: Boolean = false,
    val showClearHistoryDialog: Boolean = false,
) {
    val hasCopyableValue: Boolean
        get() = error == null && (
            (isResultShown && rawExpression.isNotEmpty()) ||
                previewResult != null
            )

    val copyableText: String
        get() = when {
            isResultShown && rawExpression.isNotEmpty() -> formattedExpression
            previewResult != null -> previewResult
            else -> ""
        }
}
