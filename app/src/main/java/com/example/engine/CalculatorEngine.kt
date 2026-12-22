package com.example.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class CalcErrorType {
    DIVIDE_BY_ZERO,
    INVALID_EXPRESSION,
    INCOMPLETE_EXPRESSION,
    NUMBER_TOO_LARGE,
}

sealed interface EvaluationResult {
    data class Success(
        val value: BigDecimal,
        val rawValue: String,
        val formatted: String,
    ) : EvaluationResult

    data class Error(val type: CalcErrorType) : EvaluationResult
}

/**
 * Exact BigDecimal-based arithmetic expression evaluator supporting:
 * - Addition (+), subtraction (- / −), multiplication (* / ×), division (/ / ÷)
 * - Standard operator precedence (× and ÷ before + and −)
 * - Decimals and unary negation
 * - Context-aware percentage (%):
 *   - Standalone: 50% -> 0.5
 *   - Additive/subtractive: 200 + 10% -> 220, 200 - 10% -> 180
 *   - Multiplicative/divisive: 200 × 10% -> 20, 200 ÷ 50% -> 400
 */
object CalculatorEngine {

    private val MATH_CONTEXT = MathContext(16, RoundingMode.HALF_UP)
    private val MAX_ABS_VALUE = BigDecimal("1E100")
    private val SCIENTIFIC_HIGH = BigDecimal("1E12")
    private val SCIENTIFIC_LOW = BigDecimal("1E-9")
    private val HUNDRED = BigDecimal("100")
    private const val MAX_DECIMAL_PLACES = 10

    private val groupingFormatSymbols = DecimalFormatSymbols(Locale.US)
    private val scientificFormat = DecimalFormat("0.######E0", groupingFormatSymbols)

    private sealed interface Token {
        data class NumberToken(val value: BigDecimal, val hasPercent: Boolean) : Token
        data class OperatorToken(val op: Char) : Token
    }

    fun evaluate(expression: String): EvaluationResult {
        val cleaned = normalizeExpression(expression)
        if (cleaned.isEmpty()) {
            return EvaluationResult.Error(CalcErrorType.INCOMPLETE_EXPRESSION)
        }
        val tokens = tokenize(cleaned) ?: return EvaluationResult.Error(CalcErrorType.INVALID_EXPRESSION)
        if (tokens.isEmpty()) {
            return EvaluationResult.Error(CalcErrorType.INCOMPLETE_EXPRESSION)
        }
        val lastToken = tokens.last()
        if (lastToken is Token.OperatorToken) {
            return EvaluationResult.Error(CalcErrorType.INCOMPLETE_EXPRESSION)
        }

        return try {
            val result = evaluateTokens(tokens)
            val normalized = normalizeBigDecimal(result)
            if (normalized.abs() > MAX_ABS_VALUE) {
                EvaluationResult.Error(CalcErrorType.NUMBER_TOO_LARGE)
            } else {
                EvaluationResult.Success(
                    value = normalized,
                    rawValue = toRawString(normalized),
                    formatted = formatNumber(normalized),
                )
            }
        } catch (_: ArithmeticException) {
            EvaluationResult.Error(CalcErrorType.DIVIDE_BY_ZERO)
        } catch (_: NumberFormatException) {
            EvaluationResult.Error(CalcErrorType.INVALID_EXPRESSION)
        } catch (_: IllegalArgumentException) {
            EvaluationResult.Error(CalcErrorType.INVALID_EXPRESSION)
        }
    }

    /**
     * Evaluates a live preview result while the user is typing.
     * Returns null when the expression is empty, a single number without operators/percent,
     * or ends with an operator (so the preview quietly waits or drops trailing operator cleanly).
     */
    fun evaluatePreview(expression: String): String? {
        val normalized = normalizeExpression(expression)
        if (normalized.isEmpty()) return null

        val trimmedForPreview = if (isOperator(normalized.last())) {
            normalized.dropLast(1)
        } else {
            normalized
        }
        if (trimmedForPreview.isEmpty()) return null

        val tokens = tokenize(trimmedForPreview) ?: return null
        val hasOperatorOrPercent = tokens.any {
            it is Token.OperatorToken || (it is Token.NumberToken && it.hasPercent)
        }
        if (!hasOperatorOrPercent) return null

        return when (val result = evaluate(trimmedForPreview)) {
            is EvaluationResult.Success -> result.formatted
            is EvaluationResult.Error -> null
        }
    }

    /**
     * Formats an expression string with clean spacing around operators and thousands commas
     * inside number tokens, while preserving incomplete decimals like "12." or "12.00".
     */
    fun formatExpressionForDisplay(expression: String): String {
        if (expression.isEmpty()) return "0"
        val normalized = normalizeExpression(expression)
        val builder = StringBuilder()
        var index = 0
        while (index < normalized.length) {
            val ch = normalized[index]
            val isUnaryMinus = ch == '-' && (
                index == 0 ||
                    isOperator(normalized[index - 1])
                )
            if (ch.isDigit() || ch == '.' || isUnaryMinus) {
                val start = index
                if (isUnaryMinus) index++
                while (index < normalized.length && (normalized[index].isDigit() || normalized[index] == '.')) {
                    index++
                }
                val numberPart = normalized.substring(start, index)
                builder.append(formatPartialNumber(numberPart))
                if (index < normalized.length && normalized[index] == '%') {
                    builder.append('%')
                    index++
                }
            } else if (isOperator(ch)) {
                val displayOp = when (ch) {
                    '+' -> "+"
                    '-' -> "−"
                    '*' -> "×"
                    '/' -> "÷"
                    else -> ch.toString()
                }
                if (builder.isNotEmpty() && builder.last() != ' ') {
                    builder.append(' ')
                }
                builder.append(displayOp)
                if (index < normalized.lastIndex) {
                    builder.append(' ')
                }
                index++
            } else {
                builder.append(ch)
                index++
            }
        }
        return builder.toString()
    }

    fun formatPartialNumber(raw: String): String {
        if (raw.isEmpty() || raw == "-") return if (raw == "-") "−" else ""
        val negative = raw.startsWith('-')
        val unsigned = if (negative) raw.substring(1) else raw
        if (unsigned.contains('E', ignoreCase = true)) {
            return if (negative) "−$unsigned" else unsigned
        }
        val dotIndex = unsigned.indexOf('.')
        val integerPart = if (dotIndex >= 0) unsigned.substring(0, dotIndex) else unsigned
        val decimalPart = if (dotIndex >= 0) unsigned.substring(dotIndex) else ""
        val groupedInt = if (integerPart.isEmpty()) {
            "0"
        } else {
            buildString {
                integerPart.reversed().forEachIndexed { idx, c ->
                    if (idx > 0 && idx % 3 == 0) append(',')
                    append(c)
                }
            }.reversed()
        }
        return (if (negative) "−" else "") + groupedInt + decimalPart
    }

    fun formatNumber(value: BigDecimal): String {
        val clean = normalizeBigDecimal(value)
        if (clean.compareTo(BigDecimal.ZERO) == 0) return "0"
        val abs = clean.abs()
        return if (abs >= SCIENTIFIC_HIGH || abs < SCIENTIFIC_LOW) {
            scientificFormat.format(clean).replace('-', '−')
        } else {
            val plain = clean.setScale(MAX_DECIMAL_PLACES, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString()
            formatPartialNumber(plain)
        }
    }

    fun toRawString(value: BigDecimal): String {
        val clean = normalizeBigDecimal(value)
        if (clean.compareTo(BigDecimal.ZERO) == 0) return "0"
        val abs = clean.abs()
        return if (abs >= SCIENTIFIC_HIGH || abs < SCIENTIFIC_LOW) {
            clean.round(MATH_CONTEXT).stripTrailingZeros().toString()
        } else {
            clean.setScale(MAX_DECIMAL_PLACES, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString()
        }
    }

    fun isOperator(ch: Char): Boolean = ch == '+' || ch == '-' || ch == '*' || ch == '/' ||
        ch == '−' || ch == '×' || ch == '÷'

    fun normalizeExpression(input: String): String =
        input
            .replace(" ", "")
            .replace(",", "")
            .replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')

    private fun normalizeBigDecimal(value: BigDecimal): BigDecimal {
        val rounded = value.round(MATH_CONTEXT).stripTrailingZeros()
        return if (rounded.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else rounded
    }

    private fun tokenize(expression: String): List<Token>? {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < expression.length) {
            val ch = expression[i]
            val expectsNumber = tokens.isEmpty() || tokens.last() is Token.OperatorToken
            val isUnaryMinus = ch == '-' && expectsNumber
            if (ch.isDigit() || ch == '.' || isUnaryMinus) {
                val start = i
                if (isUnaryMinus) i++
                var hasDot = false
                var hasDigit = false
                while (i < expression.length) {
                    val curr = expression[i]
                    when {
                        curr.isDigit() -> {
                            hasDigit = true
                            i++
                        }
                        curr == '.' -> {
                            if (hasDot) return null
                            hasDot = true
                            i++
                        }
                        (curr == 'E' || curr == 'e') && hasDigit -> {
                            i++
                            if (i < expression.length && (expression[i] == '+' || expression[i] == '-')) {
                                i++
                            }
                            var expDigits = false
                            while (i < expression.length && expression[i].isDigit()) {
                                expDigits = true
                                i++
                            }
                            if (!expDigits) return null
                        }
                        else -> break
                    }
                }
                if (!hasDigit) return null
                val numberText = expression.substring(start, i)
                val parsed = numberText.toBigDecimalOrNull() ?: return null
                var hasPercent = false
                if (i < expression.length && expression[i] == '%') {
                    hasPercent = true
                    i++
                    // Reject consecutive percents on the same token unless handled cleanly
                    if (i < expression.length && expression[i] == '%') return null
                }
                tokens.add(Token.NumberToken(parsed, hasPercent))
            } else if (isOperator(ch)) {
                if (expectsNumber) return null
                tokens.add(Token.OperatorToken(ch))
                i++
            } else {
                return null
            }
        }
        return tokens
    }

    /**
     * Evaluates tokenized expression with standard precedence:
     * 1. First collapse multiplicative terms (* and /), turning x% into x / 100.
     * 2. Then evaluate additive terms (+ and -), turning (acc + y%) into acc + acc * (y / 100).
     */
    private fun evaluateTokens(tokens: List<Token>): BigDecimal {
        var idx = 0

        fun parseTerm(): Pair<BigDecimal, Boolean> {
            val firstNum = tokens[idx++] as Token.NumberToken
            var termValue = if (firstNum.hasPercent) {
                firstNum.value.divide(HUNDRED, MATH_CONTEXT)
            } else {
                firstNum.value
            }
            var termHadOnlyPercent = firstNum.hasPercent
            var hasMulDiv = false

            while (idx < tokens.size) {
                val opToken = tokens[idx]
                if (opToken !is Token.OperatorToken || (opToken.op != '*' && opToken.op != '/')) {
                    break
                }
                hasMulDiv = true
                idx++
                val nextNum = tokens[idx++] as Token.NumberToken
                val rhs = if (nextNum.hasPercent) {
                    nextNum.value.divide(HUNDRED, MATH_CONTEXT)
                } else {
                    nextNum.value
                }
                termValue = if (opToken.op == '*') {
                    termValue.multiply(rhs, MATH_CONTEXT)
                } else {
                    if (rhs.compareTo(BigDecimal.ZERO) == 0) {
                        throw ArithmeticException("Division by zero")
                    }
                    termValue.divide(rhs, MATH_CONTEXT)
                }
                termHadOnlyPercent = false
            }
            return if (hasMulDiv) {
                termValue to false
            } else {
                firstNum.value to termHadOnlyPercent
            }
        }

        val (firstRaw, firstIsStandalonePercent) = parseTerm()
        var accumulator = if (firstIsStandalonePercent) {
            firstRaw.divide(HUNDRED, MATH_CONTEXT)
        } else {
            firstRaw
        }

        while (idx < tokens.size) {
            val opToken = tokens[idx++] as Token.OperatorToken
            val (nextRaw, nextIsStandalonePercent) = parseTerm()
            val operand = if (nextIsStandalonePercent) {
                accumulator.multiply(nextRaw.divide(HUNDRED, MATH_CONTEXT), MATH_CONTEXT)
            } else {
                nextRaw
            }
            accumulator = when (opToken.op) {
                '+' -> accumulator.add(operand, MATH_CONTEXT)
                '-' -> accumulator.subtract(operand, MATH_CONTEXT)
                else -> throw IllegalArgumentException("Unexpected operator: ${opToken.op}")
            }
        }
        return accumulator
    }
}
