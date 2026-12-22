package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CalculationHistoryEntity
import com.example.data.CalculatorRepository
import com.example.data.ThemeMode
import com.example.data.ThemePreferences
import com.example.engine.CalcErrorType
import com.example.engine.CalculatorEngine
import com.example.engine.EvaluationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CalculatorViewModel(
    private val repository: CalculatorRepository,
    private val themePreferences: ThemePreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CalculatorUiState(themeMode = themePreferences.loadThemeMode()),
    )
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    val history: StateFlow<List<CalculationHistoryEntity>> = repository.history
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val base = if (state.isResultShown) "" else state.rawExpression
            val cleaned = if (state.error != null && state.error != UiErrorType.DIGIT_LIMIT_REACHED) "" else base

            // Prevent appending digits immediately after '%'
            val nextBase = if (cleaned.endsWith('%')) {
                "$cleaned*"
            } else {
                cleaned
            }

            // Enforce max digits per current number token
            val currentToken = extractCurrentNumberToken(nextBase)
            val digitCount = currentToken.count { it.isDigit() }
            if (digitCount >= MAX_DIGITS_PER_NUMBER) {
                return@update state.copy(
                    error = UiErrorType.DIGIT_LIMIT_REACHED,
                    errorShakeCounter = state.errorShakeCounter + 1,
                )
            }

            // Avoid redundant leading zeros like "00" or "5+00"
            val updated = when {
                currentToken == "0" && digit == "0" -> nextBase
                currentToken == "0" -> nextBase.dropLast(1) + digit
                currentToken == "-0" && digit == "0" -> nextBase
                currentToken == "-0" -> nextBase.dropLast(1) + digit
                else -> nextBase + digit
            }
            buildTypingState(
                state = state,
                newRawExpression = updated,
                clearPrevious = state.isResultShown,
            )
        }
    }

    fun onDecimal() {
        _uiState.update { state ->
            val base = if (state.isResultShown || (state.error != null && state.error != UiErrorType.DIGIT_LIMIT_REACHED)) {
                ""
            } else {
                state.rawExpression
            }
            val nextBase = if (base.endsWith('%')) "$base*" else base
            val currentToken = extractCurrentNumberToken(nextBase)
            if (currentToken.contains('.')) {
                return@update state
            }
            val updated = if (currentToken.isEmpty() || currentToken == "-") {
                "${nextBase}0."
            } else {
                "$nextBase."
            }
            buildTypingState(
                state = state,
                newRawExpression = updated,
                clearPrevious = state.isResultShown,
            )
        }
    }

    fun onOperator(op: Char) {
        val canonicalOp = when (op) {
            '×' -> '*'
            '÷' -> '/'
            '−' -> '-'
            else -> op
        }
        _uiState.update { state ->
            if (state.error != null && state.error != UiErrorType.DIGIT_LIMIT_REACHED) {
                return@update state.copy(error = null)
            }
            val expr = state.rawExpression
            if (expr.isEmpty()) {
                return@update if (canonicalOp == '-') {
                    buildTypingState(state, "-", clearPrevious = false)
                } else {
                    state
                }
            }
            if (expr == "-") {
                return@update if (canonicalOp == '+') {
                    buildTypingState(state, "", clearPrevious = false)
                } else {
                    state
                }
            }
            val last = expr.last()
            val updated = if (CalculatorEngine.isOperator(last)) {
                expr.dropLast(1) + canonicalOp
            } else {
                expr + canonicalOp
            }
            buildTypingState(state, updated, clearPrevious = false)
        }
    }

    fun onPercent() {
        _uiState.update { state ->
            if (state.error != null && state.error != UiErrorType.DIGIT_LIMIT_REACHED) {
                return@update state
            }
            val expr = state.rawExpression
            if (expr.isEmpty()) return@update state
            val last = expr.last()
            if (CalculatorEngine.isOperator(last) || last == '%' || last == '.') {
                return@update state
            }
            buildTypingState(state, "$expr%", clearPrevious = false)
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            if (state.error != null && state.error != UiErrorType.DIGIT_LIMIT_REACHED) {
                return@update state.copy(error = null)
            }
            val expr = state.rawExpression
            if (expr.isEmpty()) {
                return@update buildTypingState(state, "-", clearPrevious = false)
            }
            if (expr == "-") {
                return@update buildTypingState(state, "", clearPrevious = false)
            }
            val last = expr.last()
            if (CalculatorEngine.isOperator(last)) {
                return@update state
            }

            // Locate start of the last number token (including optional trailing '%' or leading unary '-')
            val hasTrailingPercent = expr.endsWith('%')
            val withoutPercent = if (hasTrailingPercent) expr.dropLast(1) else expr
            var tokenStart = withoutPercent.length
            while (tokenStart > 0 && (withoutPercent[tokenStart - 1].isDigit() || withoutPercent[tokenStart - 1] == '.')) {
                tokenStart--
            }
            val hasUnaryMinus = tokenStart > 0 &&
                withoutPercent[tokenStart - 1] == '-' &&
                (tokenStart == 1 || CalculatorEngine.isOperator(withoutPercent[tokenStart - 2]))

            val updated = if (hasUnaryMinus) {
                val prefix = withoutPercent.substring(0, tokenStart - 1)
                val number = withoutPercent.substring(tokenStart)
                prefix + number + if (hasTrailingPercent) "%" else ""
            } else {
                val prefix = withoutPercent.substring(0, tokenStart)
                val number = withoutPercent.substring(tokenStart)
                prefix + "-" + number + if (hasTrailingPercent) "%" else ""
            }
            buildTypingState(state, updated, clearPrevious = false)
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            if (state.error != null) {
                return@update state.copy(error = null)
            }
            if (state.rawExpression.isEmpty()) {
                return@update state.copy(previousExpression = null, previewResult = null, isResultShown = false)
            }
            val updated = state.rawExpression.dropLast(1)
            buildTypingState(state, updated, clearPrevious = state.isResultShown)
        }
    }

    fun onClear() {
        _uiState.value = CalculatorUiState(
            themeMode = _uiState.value.themeMode,
            showHistorySheet = _uiState.value.showHistorySheet,
            showClearHistoryDialog = _uiState.value.showClearHistoryDialog,
        )
    }

    fun onEquals() {
        val currentState = _uiState.value
        val raw = currentState.rawExpression
        if (raw.isEmpty()) return

        when (val result = CalculatorEngine.evaluate(raw)) {
            is EvaluationResult.Success -> {
                val prettyExpr = CalculatorEngine.formatExpressionForDisplay(raw)
                val isSameSingleValue = !raw.any { CalculatorEngine.isOperator(it) || it == '%' } &&
                    currentState.isResultShown
                _uiState.update { state ->
                    state.copy(
                        rawExpression = result.rawValue,
                        formattedExpression = result.formatted,
                        previousExpression = "$prettyExpr =",
                        previewResult = null,
                        activeTrailingOperator = null,
                        isResultShown = true,
                        error = null,
                    )
                }
                if (!isSameSingleValue && shouldSaveToHistory(raw, result.formatted, prettyExpr)) {
                    viewModelScope.launch {
                        repository.saveCalculation(
                            expression = prettyExpr,
                            result = result.formatted,
                            rawResult = result.rawValue,
                        )
                    }
                }
            }
            is EvaluationResult.Error -> {
                val uiError = when (result.type) {
                    CalcErrorType.DIVIDE_BY_ZERO -> UiErrorType.DIVIDE_BY_ZERO
                    CalcErrorType.INVALID_EXPRESSION -> UiErrorType.INVALID_EXPRESSION
                    CalcErrorType.INCOMPLETE_EXPRESSION -> UiErrorType.INCOMPLETE_EXPRESSION
                    CalcErrorType.NUMBER_TOO_LARGE -> UiErrorType.NUMBER_TOO_LARGE
                }
                _uiState.update { state ->
                    state.copy(
                        error = uiError,
                        previewResult = null,
                        errorShakeCounter = state.errorShakeCounter + 1,
                    )
                }
            }
        }
    }

    fun onReuseHistoryResult(entry: CalculationHistoryEntity) {
        _uiState.update { state ->
            state.copy(
                rawExpression = entry.rawResult,
                formattedExpression = CalculatorEngine.formatExpressionForDisplay(entry.rawResult),
                previousExpression = "${entry.expression} =",
                previewResult = null,
                activeTrailingOperator = null,
                isResultShown = true,
                error = null,
                showHistorySheet = false,
            )
        }
    }

    fun onReuseHistoryExpression(entry: CalculationHistoryEntity) {
        val normalized = CalculatorEngine.normalizeExpression(entry.expression)
        _uiState.update { state ->
            buildTypingState(
                state = state.copy(showHistorySheet = false),
                newRawExpression = normalized,
                clearPrevious = true,
            )
        }
    }

    fun onDeleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteEntry(id)
        }
    }

    fun onRequestClearHistory() {
        _uiState.update { it.copy(showClearHistoryDialog = true) }
    }

    fun onDismissClearHistoryDialog() {
        _uiState.update { it.copy(showClearHistoryDialog = false) }
    }

    fun onConfirmClearHistory() {
        _uiState.update { it.copy(showClearHistoryDialog = false) }
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    fun onOpenHistory() {
        _uiState.update { it.copy(showHistorySheet = true) }
    }

    fun onCloseHistory() {
        _uiState.update { it.copy(showHistorySheet = false) }
    }

    fun onToggleTheme(currentlyDark: Boolean) {
        val nextMode = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        themePreferences.saveThemeMode(nextMode)
        _uiState.update { it.copy(themeMode = nextMode) }
    }

    private fun buildTypingState(
        state: CalculatorUiState,
        newRawExpression: String,
        clearPrevious: Boolean,
    ): CalculatorUiState {
        val trailingOp = newRawExpression.lastOrNull()?.let { ch ->
            when {
                ch == '*' -> '×'
                ch == '/' -> '÷'
                ch == '+' -> '+'
                ch == '-' && newRawExpression.length > 1 && !CalculatorEngine.isOperator(newRawExpression[newRawExpression.length - 2]) -> '−'
                else -> null
            }
        }
        return state.copy(
            rawExpression = newRawExpression,
            formattedExpression = CalculatorEngine.formatExpressionForDisplay(newRawExpression),
            previewResult = CalculatorEngine.evaluatePreview(newRawExpression),
            previousExpression = if (clearPrevious) null else state.previousExpression,
            activeTrailingOperator = trailingOp,
            isResultShown = false,
            error = null,
        )
    }

    private fun shouldSaveToHistory(raw: String, formattedResult: String, prettyExpr: String): Boolean {
        val hasOperatorOrPercent = raw.any { it == '+' || it == '*' || it == '/' || it == '%' } ||
            raw.drop(1).contains('-')
        return hasOperatorOrPercent && prettyExpr != formattedResult
    }

    private fun extractCurrentNumberToken(expr: String): String {
        if (expr.isEmpty()) return ""
        var i = expr.length
        while (i > 0 && (expr[i - 1].isDigit() || expr[i - 1] == '.')) {
            i--
        }
        val hasUnaryMinus = i > 0 &&
            expr[i - 1] == '-' &&
            (i == 1 || CalculatorEngine.isOperator(expr[i - 2]))
        return if (hasUnaryMinus) expr.substring(i - 1) else expr.substring(i)
    }

    class Factory(
        private val repository: CalculatorRepository,
        private val themePreferences: ThemePreferences,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalculatorViewModel(repository, themePreferences) as T
        }
    }

    private companion object {
        const val MAX_DIGITS_PER_NUMBER = 15
    }
}
