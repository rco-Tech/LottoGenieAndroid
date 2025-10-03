package com.example.mylottogenie

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(lotteryName: String, navController: NavController) {
    var generatedNumbers by remember { mutableStateOf<List<Int>>(emptyList()) }
    var showBuyMeACoffeeDialog by remember { mutableStateOf(false) }

    // Dynamic colors based on lottery name
    val cardColor = when (lotteryName) {
        "Set for Life" -> SetForLifeCardGreen
        "Euromillions" -> EuromillionsCardBlue
        else -> LottoCardPurple
    }
    val buttonColor = when (lotteryName) {
        "Set for Life" -> SetForLifeButtonGreen
        "Euromillions" -> EuromillionsButtonBlue
        else -> LottoButtonPurple
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(lotteryName, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = White,
                    navigationIconContentColor = White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showBuyMeACoffeeDialog = true },
                containerColor = GreenishCyan,
                contentColor = Black
            ) {
                Icon(Icons.Default.Coffee, contentDescription = "Buy Me a Coffee")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LotteryInfoCard(lotteryName = lotteryName, cardColor = cardColor)
                Spacer(modifier = Modifier.height(24.dp))

                if (generatedNumbers.isEmpty()) {
                    GeneratePromptCard()
                } else {
                    GeneratedNumbersCard(numbers = generatedNumbers, lotteryName = lotteryName)
                }
                Spacer(modifier = Modifier.height(24.dp))

                GenerateButton(
                    lotteryName = lotteryName,
                    buttonColor = buttonColor
                ) { numbers ->
                    generatedNumbers = numbers
                    HistoryRepository.addToHistory(lotteryName, numbers)
                }
                Spacer(modifier = Modifier.height(24.dp))

                LotteryTipsCard(lotteryName = lotteryName)
                Spacer(modifier = Modifier.weight(1f))
            }
            if (showBuyMeACoffeeDialog) {
                BuyMeACoffeeOverlay(onDismiss = { showBuyMeACoffeeDialog = false })
            }
        }
    }
}

@Composable
fun LotteryInfoCard(lotteryName: String, cardColor: Color) {
    val icon = when (lotteryName) {
        "Set for Life" -> Icons.Default.DateRange
        "Euromillions" -> Icons.Default.Star
        else -> Icons.Filled.Casino // Corrected icon reference
    }
    val description = when (lotteryName) {
        "Set for Life" -> "£10,000 every month for 30 years"
        "Euromillions" -> "Europe's biggest lottery"
        else -> "UK's original lottery"
    }
    val details = when (lotteryName) {
        "Set for Life" -> "Pick 5 main numbers from 1-47 and 1 Life Ball from 1-10. Match all numbers to win the top prize of £10,000 every month for 30 years!"
        "Euromillions" -> "Pick 5 main numbers from 1-50 and 2 Lucky Stars from 1-12. Jackpots start at €17 million and can roll over to €240 million!"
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
                    tint = White
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(lotteryName, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = White)
                    Text(description, fontSize = 14.sp, color = White)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(details, fontSize = 16.sp, color = White)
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
                else -> { // Lotto
                    NumberRow(numbers = numbers, color = MainNumberPurple)
                }
            }
        }
    }
}

@Composable
fun GenerateButton(lotteryName: String, buttonColor: Color, onGenerate: (List<Int>) -> Unit) {
    Button(
        onClick = {
            val numbers = NumberGenerator.generateNumbers(lotteryName)
            onGenerate(numbers)
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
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
        else -> listOf(
            "Draws take place every Wednesday & Saturday at 8pm",
            "Lotto Plus 5: Extra £1 million prizes available",
            "Odds of winning jackpot: 1 in 45,057,474"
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