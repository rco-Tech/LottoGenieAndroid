package com.example.mylottogenie

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DisclaimerText() {
    Text(
        text = "Please play responsibly. Lottery games should be played for entertainment only. " +
                "Generated numbers are completely random and do not guarantee any winnings.",
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(16.dp),
        fontSize = 12.sp,
        color = Color.Gray
    )
}