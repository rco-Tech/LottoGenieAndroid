package com.example.mylottogenie

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mylottogenie.ui.theme.ButtonRed
import com.example.mylottogenie.ui.theme.MainNumberPurple
import com.example.mylottogenie.ui.theme.SpecialNumberOrange
import com.example.mylottogenie.ui.theme.SubTextColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.navigation.NavController

@Composable
fun HistoryScreen(navController: NavController) {
    val history = HistoryRepository.history

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Text(
                text = "Number History",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "View your previously generated lottery numbers",
                style = MaterialTheme.typography.bodyMedium,
                color = SubTextColor
            )
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { HistoryRepository.clearHistory() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ButtonRed)
                    ) {
                        Text("CLEAR ALL HISTORY")
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (history.isEmpty()) {
            item {
                Text(
                    "No history yet. Generate some numbers to see them here.",
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            items(history) { item ->
                HistoryItemCard(item = item)
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            DisclaimerText()
            CopyrightText(navController)
        }
    }
}

@Composable
fun HistoryItemCard(item: HistoryItem) {
    val sdf = SimpleDateFormat("dd/MM/yyyy, HH:mm", Locale.getDefault())
    val date = Date(item.timestamp)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.lotteryName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = sdf.format(date),
                    style = MaterialTheme.typography.bodySmall,
                    color = SubTextColor
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            when (item.lotteryName) {
                "Set for Life" -> {
                    val mainNumbers = item.numbers.take(5)
                    val lifeBall = item.numbers.takeLast(1)
                    Text("Main Numbers:")
                    NumberRow(numbers = mainNumbers, color = MainNumberPurple)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Life Ball:")
                    NumberRow(numbers = lifeBall, color = SpecialNumberOrange)
                }
                "Euromillions" -> {
                    val mainNumbers = item.numbers.take(5)
                    val luckyStars = item.numbers.takeLast(2)
                    Text("Main Numbers:")
                    NumberRow(numbers = mainNumbers, color = MainNumberPurple)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Lucky Stars:")
                    NumberRow(numbers = luckyStars, color = SpecialNumberOrange)
                }
                else -> { // Lotto
                    Text("Your Numbers:")
                    NumberRow(numbers = item.numbers, color = MainNumberPurple)
                }
            }
        }
    }
}

@Composable
fun NumberRow(numbers: List<Int>, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        numbers.forEach { number ->
            NumberCircle(number = number, color = color)
        }
    }
}

@Composable
fun NumberCircle(number: Int, color: Color) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = String.format("%02d", number),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}
