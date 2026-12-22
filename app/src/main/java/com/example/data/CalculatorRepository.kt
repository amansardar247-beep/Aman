package com.example.data

import kotlinx.coroutines.flow.Flow

class CalculatorRepository(
    private val historyDao: CalculationHistoryDao,
) {
    val history: Flow<List<CalculationHistoryEntity>> = historyDao.getAllHistory()

    suspend fun saveCalculation(expression: String, result: String, rawResult: String) {
        historyDao.insert(
            CalculationHistoryEntity(
                expression = expression,
                result = result,
                rawResult = rawResult,
                timestamp = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteEntry(id: Long) {
        historyDao.deleteById(id)
    }

    suspend fun clearAll() {
        historyDao.clearAll()
    }
}
