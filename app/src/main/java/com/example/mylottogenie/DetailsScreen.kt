package com.example.mylottogenie

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mylottogenie.ui.theme.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime

@Composable
fun DetailsScreen(lotteryName: String, navController: NavController) {
    var generatedNumbers by remember { mutableStateOf<List<Int>>(emptyList()) }
    var preferredNumbersText by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var countdown by remember { mutableStateOf("") }

    LaunchedEffect(lotteryName) {
        while (true) {
            countdown = calculateCountdown(lotteryName)
            delay(1000)
        }
    }

    val cardColor = when (lotteryName) {
        "Set for Life" -> SetForLifeCardGreen
        "Euromillions" -> EuromillionsCardBlue
        "Lotto" -> LottoCardPurple
        "Thunderball" -> ThunderballCardYellow
        "Lotto HotPicks" -> HotPicksCardRed
        "EuroMillions HotPicks" -> HotPicksCardDarkOrange
        else -> LottoCardPurple
    }
    val buttonColor = when (lotteryName) {
        "Set for Life" -> SetForLifeButtonGreen
        "Euromillions" -> EuromillionsButtonBlue
        "Lotto" -> LottoButtonPurple
        "Thunderball" -> ThunderballButtonYellow
        "Lotto HotPicks" -> HotPicksButtonRed
        "EuroMillions HotPicks" -> HotPicksButtonRed
        else -> LottoButtonPurple
    }
    val textColor = when (lotteryName) {
        "Thunderball" -> ThunderballTextColor
        else -> White
    }
    val countdownColor = when (lotteryName) {
        "Thunderball" -> ThunderballTextColor.copy(alpha = 0.7f)
        else -> Color.LightGray
    }

    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("Invalid Number") },
            text = { Text(errorMessage) },
            confirmButton = {
                Button(onClick = { showErrorDialog = false }) {
                    Text("OK")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LotteryInfoCard(
            lotteryName = lotteryName,
            cardColor = cardColor,
            countdown = countdown,
            textColor = textColor,
            countdownColor = countdownColor
        )
        Spacer(modifier = Modifier.height(24.dp))

        if (generatedNumbers.isEmpty()) {
            GeneratePromptCard()
        } else {
            GeneratedNumbersCard(numbers = generatedNumbers, lotteryName = lotteryName)
        }
        Spacer(modifier = Modifier.height(24.dp))

        PreferredNumbersInput(preferredNumbersText) { preferredNumbersText = it }
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    preferredNumbersText = ""
                    generatedNumbers = emptyList()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkGray)
            ) {
                Icon(Icons.Default.Clear, "Clear", modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Clear", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            GenerateButton(
                modifier = Modifier.weight(1f),
                buttonColor = buttonColor
            ) {
                val preferred = preferredNumbersText.split(",").mapNotNull { it.trim().toIntOrNull() }
                val (valid, message) = validateNumbers(preferred, lotteryName)
                if (valid) {
                    val generated = NumberGenerator.generateNumbers(lotteryName, preferred)
                    generatedNumbers = generated
                    HistoryRepository.addToHistory(lotteryName, generated)
                } else {
                    errorMessage = message
                    showErrorDialog = true
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        LotteryTipsCard(lotteryName = lotteryName)
        Spacer(modifier = Modifier.height(24.dp))
        CopyrightText(navController)
    }
}

private fun calculateCountdown(lotteryName: String): String {
    val now = ZonedDateTime.now()
    val (drawDays, drawTime) = when (lotteryName) {
        "Set for Life" -> listOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY) to LocalTime.of(20, 0)
        "Euromillions" -> listOf(DayOfWeek.TUESDAY, DayOfWeek.FRIDAY) to LocalTime.of(20, 45)
        "Lotto" -> listOf(DayOfWeek.WEDNESDAY, DayOfWeek.SATURDAY) to LocalTime.of(20, 0)
        "Thunderball" -> listOf(DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY) to LocalTime.of(20, 0)
        "Lotto HotPicks" -> listOf(DayOfWeek.WEDNESDAY, DayOfWeek.SATURDAY) to LocalTime.of(20, 0)
        "EuroMillions HotPicks" -> listOf(DayOfWeek.TUESDAY, DayOfWeek.FRIDAY) to LocalTime.of(20, 45)
        else -> return ""
    }

    var nextDrawDate = now.toLocalDate()
    while (true) {
        if (nextDrawDate.dayOfWeek in drawDays) {
            val nextDrawDateTime = ZonedDateTime.of(nextDrawDate, drawTime, now.zone)
            if (nextDrawDateTime.isAfter(now)) {
                val duration = Duration.between(now, nextDrawDateTime)
                val days = duration.toDays()
                val hours = duration.toHours() % 24
                val minutes = duration.toMinutes() % 60
                val seconds = duration.toSeconds() % 60

                return "Next draw in: ${days}d ${hours}h ${minutes}m ${seconds}s"
            }
        }
        nextDrawDate = nextDrawDate.plusDays(1)
    }
}

fun validateNumbers(numbers: List<Int>, lotteryName: String): Pair<Boolean, String> {
    val ranges = when (lotteryName) {
        "Set for Life" -> listOf(1..47, 1..10)
        "Euromillions" -> listOf(1..50, 1..12)
        "Lotto" -> listOf(1..59)
        "Thunderball" -> listOf(1..39, 1..14)
        "Lotto HotPicks" -> listOf(1..59)
        "EuroMillions HotPicks" -> listOf(1..50)
        else -> listOf(1..59)
    }

    for (number in numbers) {
        var inRange = false
        for (range in ranges) {
            if (number in range) {
                inRange = true
                break
            }
        }
        if (!inRange) {
            return Pair(false, "Number $number is not valid for $lotteryName. Please check the number ranges and try again.")
        }
    }
    return Pair(true, "")
}

@Composable
fun PreferredNumbersInput(value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Enter preferred numbers (e.g. 5,12,23)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun LotteryInfoCard(
    lotteryName: String,
    cardColor: Color,
    countdown: String,
    textColor: Color,
    countdownColor: Color
) {
    val icon = when (lotteryName) {
        "Set for Life" -> Icons.Default.DateRange
        "Euromillions" -> Icons.Default.Star
        "Lotto" -> Icons.Filled.Casino
        "Thunderball" -> Icons.Default.Bolt
        "Lotto HotPicks" -> Icons.Default.LocalFireDepartment
        "EuroMillions HotPicks" -> Icons.Default.LocalFireDepartment
        else -> Icons.Filled.Casino
    }
    val description = when (lotteryName) {
        "Set for Life" -> "£10,000 every month for 30 years"
        "Euromillions" -> "Europe's biggest lottery"
        "Lotto" -> "UK's original lottery"
        "Thunderball" -> "Top prize of £500,000"
        "Lotto HotPicks" -> "Win £350,000 by matching 5 numbers"
        "EuroMillions HotPicks" -> "Win £1 million by matching 5 numbers"
        else -> "UK's original lottery"
    }
    val details = when (lotteryName) {
        "Set for Life" -> "Pick 5 main numbers from 1-47 and 1 Life Ball from 1-10. Match all numbers to win the top prize of £10,000 every month for 30 years!"
        "Euromillions" -> "Pick 5 main numbers from 1-50 and 2 Lucky Stars from 1-12. Jackpots start at €17 million and can roll over to €240 million!"
        "Lotto" -> "Pick 6 numbers from 1-59. The UK's National Lottery game since 1994. Jackpots start at £2 million and can roll over to create huge prizes!"
        "Thunderball" -> "Pick 5 main numbers from 1-39 and 1 Thunderball from 1-14. Match all numbers to win the top prize of £500,000!"
        "Lotto HotPicks" -> "Pick 5 main numbers from 1-59. Uses the main Lotto draw. Match all 5 numbers to win the top prize of £350,000!"
        "EuroMillions HotPicks" -> "Pick 5 main numbers from 1-50. Uses the main EuroMillions draw. Match all 5 numbers to win the top prize of £1 million!"
        else -> "Pick 6 numbers from 1-59. The UK's National Lottery game since 1994. Jackpots start at £2 million and can roll over to create huge prizes!"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = textColor
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(lotteryName, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = textColor)
                    Text(description, fontSize = 14.sp, color = textColor)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(details, fontSize = 16.sp, color = textColor)
            Spacer(modifier = Modifier.height(8.dp))
            Text(countdown, fontSize = 12.sp, color = countdownColor, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GeneratePromptCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Tap \"Generate Numbers\" to see your\nlucky numbers!",
                textAlign = TextAlign.Center,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextColor
            )
        }
    }
}

@Composable
fun GeneratedNumbersCard(numbers: List<Int>, lotteryName: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Your lucky numbers are:",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            when (lotteryName) {
                "Set for Life" -> {
                    val mainNumbers = numbers.take(5)
                    val lifeBall = numbers.takeLast(1)
                    NumberRow(numbers = mainNumbers, color = MainNumberPurple)
                    Spacer(modifier = Modifier.height(8.dp))
                    NumberRow(numbers = lifeBall, color = SpecialNumberOrange)
                }
                "Euromillions" -> {
                    val mainNumbers = numbers.take(5)
                    val luckyStars = numbers.takeLast(2)
                    NumberRow(numbers = mainNumbers, color = MainNumberPurple)
                    Spacer(modifier = Modifier.height(8.dp))
                    NumberRow(numbers = luckyStars, color = SpecialNumberOrange)
                }
                "Thunderball" -> {
                    val mainNumbers = numbers.take(5)
                    val thunderball = numbers.takeLast(1)
                    NumberRow(numbers = mainNumbers, color = MainNumberPurple)
                    Spacer(modifier = Modifier.height(8.dp))
                    NumberRow(numbers = thunderball, color = SpecialNumberOrange)
                }
                else -> {
                    NumberRow(numbers = numbers, color = MainNumberPurple)
                }
            }
        }
    }
}

@Composable
fun GenerateButton(modifier: Modifier = Modifier, buttonColor: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
    ) {
        Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Generate",
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Generate Numbers", fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun LotteryTipsCard(lotteryName: String) {
    val tips = when (lotteryName) {
        "Set for Life" -> listOf(
            "Draws take place every Monday & Thursday at 8pm",
            "Second prize: £10,000 for one year",
            "Third prize: £3,000"
        )
        "Euromillions" -> listOf(
            "Draws take place every Tuesday & Friday at 8:45pm",
            "Available in 9 European countries",
            "Odds of winning jackpot: 1 in 139,838,160"
        )
        "Lotto" -> listOf(
            "Draws take place every Wednesday & Saturday at 8pm",
            "Lotto Plus 5: Extra £1 million prizes available",
            "Odds of winning jackpot: 1 in 45,057,474"
        )
        "Thunderball" -> listOf(
            "Draws take place every Tuesday, Wednesday, Friday, and Saturday at 8pm",
            "Top prize is £500,000",
            "Odds of winning jackpot: 1 in 8,060,598"
        )
        "Lotto HotPicks" -> listOf(
            "Draws take place every Wednesday & Saturday at 8pm",
            "Uses the same numbers as the main Lotto draw",
            "Odds of winning Pick 5: 1 in 834,398"
        )
        "EuroMillions HotPicks" -> listOf(
            "Draws take place every Tuesday & Friday at 8:45pm",
            "Uses the same numbers as the main EuroMillions draw",
            "Odds of winning Pick 5: 1 in 2,118,760"
        )
        else -> listOf(
            "Remember to play responsibly"
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = "Tips",
                    tint = IconTint
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$lotteryName Tips",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            tips.forEach { tip ->
                Text(
                    text = "• $tip",
                    modifier = Modifier.padding(bottom = 4.dp),
                    color = SubTextColor
                )
            }
            Text(
                text = "• Remember to play responsibly",
                modifier = Modifier.padding(bottom = 4.dp),
                color = SubTextColor
            )
        }
    }
}
