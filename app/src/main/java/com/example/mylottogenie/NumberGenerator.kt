package com.example.mylottogenie

object NumberGenerator {

    fun generateNumbers(lotteryName: String, preferredNumbers: List<Int> = emptyList()): List<Int> {
        return when (lotteryName) {
            "Set for Life" -> generateSetForLifeNumbers(preferredNumbers)
            "Euromillions" -> generateEuromillionsNumbers(preferredNumbers)
            "Lotto" -> generateLottoNumbers(preferredNumbers)
            "Thunderball" -> generateThunderballNumbers(preferredNumbers)
            "Lotto HotPicks" -> generateLottoHotPicksNumbers(preferredNumbers)
            "EuroMillions HotPicks" -> generateEuroMillionsHotPicksNumbers(preferredNumbers)
            else -> emptyList()
        }
    }

    private fun generateRemainingNumbers(range: IntRange, count: Int, exclude: List<Int>): List<Int> {
        return (range.toList() - exclude.toSet()).shuffled().take(count)
    }

    private fun generateSetForLifeNumbers(preferred: List<Int>): List<Int> {
        val mainNumbers = preferred.filter { it in 1..47 }.distinct()
        val remainingMain = 5 - mainNumbers.size
        val newMain = generateRemainingNumbers(1..47, remainingMain, mainNumbers)

        val lifeBall = preferred.filter { it in 1..10 }.distinct()
        val remainingLife = 1 - lifeBall.size
        val newLife = generateRemainingNumbers(1..10, remainingLife, lifeBall)

        return (mainNumbers + newMain).sorted() + (lifeBall + newLife).sorted()
    }

    private fun generateEuromillionsNumbers(preferred: List<Int>): List<Int> {
        val mainNumbers = preferred.filter { it in 1..50 }.distinct()
        val remainingMain = 5 - mainNumbers.size
        val newMain = generateRemainingNumbers(1..50, remainingMain, mainNumbers)

        val luckyStars = preferred.filter { it in 1..12 }.distinct()
        val remainingStars = 2 - luckyStars.size
        val newStars = generateRemainingNumbers(1..12, remainingStars, luckyStars)

        return (mainNumbers + newMain).sorted() + (luckyStars + newStars).sorted()
    }

    private fun generateLottoNumbers(preferred: List<Int>): List<Int> {
        val mainNumbers = preferred.filter { it in 1..59 }.distinct()
        val remaining = 6 - mainNumbers.size
        val newNumbers = generateRemainingNumbers(1..59, remaining, mainNumbers)
        return (mainNumbers + newNumbers).sorted()
    }

    private fun generateThunderballNumbers(preferred: List<Int>): List<Int> {
        val mainNumbers = preferred.filter { it in 1..39 }.distinct()
        val remainingMain = 5 - mainNumbers.size
        val newMain = generateRemainingNumbers(1..39, remainingMain, mainNumbers)

        val thunderball = preferred.filter { it in 1..14 }.distinct()
        val remainingThunderball = 1 - thunderball.size
        val newThunderball = generateRemainingNumbers(1..14, remainingThunderball, thunderball)

        return (mainNumbers + newMain).sorted() + (thunderball + newThunderball).sorted()
    }

    private fun generateLottoHotPicksNumbers(preferred: List<Int>): List<Int> {
        val mainNumbers = preferred.filter { it in 1..59 }.distinct()
        val remaining = 5 - mainNumbers.size
        val newNumbers = generateRemainingNumbers(1..59, remaining, mainNumbers)
        return (mainNumbers + newNumbers).sorted()
    }

    private fun generateEuroMillionsHotPicksNumbers(preferred: List<Int>): List<Int> {
        val mainNumbers = preferred.filter { it in 1..50 }.distinct()
        val remaining = 5 - mainNumbers.size
        val newNumbers = generateRemainingNumbers(1..50, remaining, mainNumbers)
        return (mainNumbers + newNumbers).sorted()
    }
}