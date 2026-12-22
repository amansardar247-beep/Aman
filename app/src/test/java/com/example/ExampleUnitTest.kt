package com.example

import com.example.engine.CalcErrorType
import com.example.engine.CalculatorEngine
import com.example.engine.EvaluationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    private fun expectSuccess(expr: String, expectedFormatted: String) {
        val result = CalculatorEngine.evaluate(expr)
        assertTrue("Expected success for '$expr' but got $result", result is EvaluationResult.Success)
        assertEquals(expectedFormatted, (result as EvaluationResult.Success).formatted)
    }

    private fun expectError(expr: String, expectedError: CalcErrorType) {
        val result = CalculatorEngine.evaluate(expr)
        assertTrue("Expected error $expectedError for '$expr' but got $result", result is EvaluationResult.Error)
        assertEquals(expectedError, (result as EvaluationResult.Error).type)
    }

    @Test
    fun basicArithmeticWorks() {
        expectSuccess("12+8", "20")
        expectSuccess("25−9", "16")
        expectSuccess("6×7", "42")
        expectSuccess("144÷12", "12")
    }

    @Test
    fun operatorPrecedenceWorks() {
        expectSuccess("2+3×4", "14")
        expectSuccess("20−12÷3", "16")
        expectSuccess("10+5×2−4÷2", "18")
    }

    @Test
    fun decimalsAvoidFloatingPointNoise() {
        expectSuccess("0.1+0.2", "0.3")
        expectSuccess("1.5×2.4", "3.6")
        expectSuccess("10÷4", "2.5")
    }

    @Test
    fun smartPercentagesWork() {
        expectSuccess("50%", "0.5")
        expectSuccess("200+10%", "220")
        expectSuccess("200−10%", "180")
        expectSuccess("200×10%", "20")
        expectSuccess("200÷50%", "400")
    }

    @Test
    fun negativeNumbersWork() {
        expectSuccess("-5+8", "3")
        expectSuccess("8×-2", "−16")
        expectSuccess("-10÷-2", "5")
    }

    @Test
    fun errorsAreHandledGracefully() {
        expectError("10÷0", CalcErrorType.DIVIDE_BY_ZERO)
        expectError("10+", CalcErrorType.INCOMPLETE_EXPRESSION)
        expectError("", CalcErrorType.INCOMPLETE_EXPRESSION)
        expectError("5..2+1", CalcErrorType.INVALID_EXPRESSION)
    }

    @Test
    fun displayFormattingAndPreviewWork() {
        assertEquals("1,250 + 340", CalculatorEngine.formatExpressionForDisplay("1250+340"))
        assertEquals("1,590", CalculatorEngine.evaluatePreview("1250+340"))
        assertNull(CalculatorEngine.evaluatePreview("1250+"))
        assertEquals("1,250", CalculatorEngine.evaluatePreview("1000+250+"))
        assertNull(CalculatorEngine.evaluatePreview("1250"))
        assertEquals("0.5", CalculatorEngine.evaluatePreview("50%"))
    }
}
