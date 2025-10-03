package com.example.mylottogenie

import kotlin.random.Random

object NumberGenerator {

    fun generateNumbers(lotteryName: String): List<Int> {
        return when (lotteryName) {
            "Set for Life" -> generateSetForLifeNumbers()
            "Euromillions" -> generateEuromillionsNumbers()
            "Lotto" -> generateLottoNumbers()
            else -> emptyList()
        }
    }

    private fun generateSetForLifeNumbers(): List<Int> {
        val mainNumbers = (1..47).shuffled().take(5)
        val lifeBall = (1..10).shuffled().take(1)
        return mainNumbers + lifeBall
    }

    private fun generateEuromillionsNumbers(): List<Int> {
        val mainNumbers = (1..50).shuffled().take(5)
        val luckyStars = (1..12).shuffled().take(2)
        return mainNumbers + luckyStars
    }

    private fun generateLottoNumbers(): List<Int> {
        return (1..59).shuffled().take(6)
    }
}