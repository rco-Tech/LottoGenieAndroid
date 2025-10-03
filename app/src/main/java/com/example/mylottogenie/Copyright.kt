package com.example.mylottogenie

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mylottogenie.ui.theme.SubTextColor

@Composable
fun CopyrightText(navController: NavController) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).clickable { navController.navigate("about") },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "jroTechⓒ",
            color = SubTextColor,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}
