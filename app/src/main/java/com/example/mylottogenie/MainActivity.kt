package com.example.mylottogenie

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mylottogenie.ui.theme.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        HistoryRepository.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            MyLottoGenieTheme {
                AppNavigator()
            }
        }
    }
}

@Composable
fun AppNavigator() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            LottoApp(navController = navController)
        }
        composable("details/{lotteryName}") { backStackEntry ->
            DetailsScreen(
                lotteryName = backStackEntry.arguments?.getString("lotteryName") ?: "",
                navController = navController
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LottoApp(navController: NavController) {
    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()
    var showBuyMeACoffeeDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
        CenterAlignedTopAppBar(
            title = { Text("Lottery Number Generator", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Black,
                titleContentColor = White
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
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            Column(modifier = Modifier.background(Black)) {
                TabRow(
                    selectedTabIndex = pagerState.currentPage,
                    containerColor = Black,
                    contentColor = White,
                    indicator = {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(it[pagerState.currentPage]),
                            color = White
                        )
                    }
                ) {
                    Tab(
                        selected = pagerState.currentPage == 0,
                        onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                        text = { Text("GENERATOR") }
                    )
                    Tab(
                        selected = pagerState.currentPage == 1,
                        onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                        text = { Text("HISTORY") }
                    )
                }

                HorizontalPager(state = pagerState) {
                    when (it) {
                        0 -> HomeScreen(navController = navController)
                        1 -> HistoryScreen()
                    }
                }
            }
            if (showBuyMeACoffeeDialog) {
                BuyMeACoffeeOverlay(onDismiss = { showBuyMeACoffeeDialog = false })
            }
        }
    }
}

@Composable
fun BuyMeACoffeeOverlay(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val paypalUrl = "https://www.paypal.com/qrcodes/p2pqrc/M7X58XGQZJMKG"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .clickable(enabled = false) {},
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Buy Me a Coffee", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = White)
                Spacer(Modifier.height(8.dp))
                Text(
                    "If you enjoy this app, please consider supporting its development.",
                    fontSize = 14.sp,
                    color = TextColor,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = AppPurple)
                    ) { Text("CANCEL") }
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(paypalUrl))
                            context.startActivity(intent)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AppPurple)
                    ) { Text("GO TO PAYPAL") }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(navController: NavController) {
    var showGeneratedNumbers by remember { mutableStateOf(false) }
    var generatedNumbers by remember { mutableStateOf<Map<String, List<Int>>>(emptyMap()) }

    if (showGeneratedNumbers) {
        GeneratedNumbersScreen(
            generatedNumbers = generatedNumbers,
            onGenerateAll = {
                generatedNumbers = mapOf(
                    "Set for Life" to NumberGenerator.generateNumbers("Set for Life"),
                    "Euromillions" to NumberGenerator.generateNumbers("Euromillions"),
                    "Lotto" to NumberGenerator.generateNumbers("Lotto")
                )
                generatedNumbers.forEach { (name, numbers) ->
                    HistoryRepository.addToHistory(name, numbers)
                }
            },
            onClearAll = { showGeneratedNumbers = false },
            onGenerateSingle = { lotteryName ->
                val currentNumbers = generatedNumbers.toMutableMap()
                val newNumbers = NumberGenerator.generateNumbers(lotteryName)
                currentNumbers[lotteryName] = newNumbers
                generatedNumbers = currentNumbers
                HistoryRepository.addToHistory(lotteryName, newNumbers)
            }
        )
    } else {
        LotterySelectionScreen(navController) {
            generatedNumbers = mapOf(
                "Set for Life" to NumberGenerator.generateNumbers("Set for Life"),
                "Euromillions" to NumberGenerator.generateNumbers("Euromillions"),
                "Lotto" to NumberGenerator.generateNumbers("Lotto")
            )
            generatedNumbers.forEach { (name, numbers) ->
                HistoryRepository.addToHistory(name, numbers)
            }
            showGeneratedNumbers = true
        }
    }
}

@Composable
fun LotterySelectionScreen(navController: NavController, onGenerateAll: () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
            .padding(16.dp)
    ) {
        item {
            LotteryCard(
                icon = Icons.Default.DateRange,
                iconColor = SetForLifeIconGreen,
                title = "Set for Life",
                shortDescription = "5 numbers + Life Ball",
                longDescription = "Pick 5 numbers from 1-47 and 1 Life Ball from 1-10. Win £10,000 every month for 30 years!",
                onClick = { navController.navigate("details/Set for Life") }
            )
            Spacer(modifier = Modifier.height(16.dp))
            LotteryCard(
                icon = Icons.Default.Star,
                iconColor = EuromillionsIconBlue,
                title = "Euromillions",
                shortDescription = "5 numbers + 2 Lucky Stars",
                longDescription = "Choose 5 numbers from 1-50 and 2 Lucky Stars from 1-12. Europe's biggest lottery!",
                onClick = { navController.navigate("details/Euromillions") }
            )
            Spacer(modifier = Modifier.height(16.dp))
            LotteryCard(
                icon = Icons.Filled.Casino,
                iconColor = LottoIconPurple,
                title = "Lotto",
                shortDescription = "6 numbers",
                longDescription = "Select 6 numbers from 1-59. The UK's original National Lottery game since 1994.",
                onClick = { navController.navigate("details/Lotto") }
            )
            Spacer(modifier = Modifier.height(32.dp))
            QuickActions(onGenerateAll = onGenerateAll, onClearAll = {})
            Spacer(modifier = Modifier.height(32.dp))
            DisclaimerText()
            CopyrightText()
        }
    }
}

@Composable
fun GeneratedNumbersScreen(
    generatedNumbers: Map<String, List<Int>>,
    onGenerateAll: () -> Unit,
    onClearAll: () -> Unit,
    onGenerateSingle: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
            .padding(16.dp)
    ) {
        item {
            GeneratedLotteryCard(
                lotteryName = "Set for Life",
                numbers = generatedNumbers["Set for Life"] ?: emptyList(),
                description = "5 Main Numbers (1-47) + 1 Life Ball (1-10)",
                onGenerate = { onGenerateSingle("Set for Life") }
            )
            Spacer(modifier = Modifier.height(16.dp))
            GeneratedLotteryCard(
                lotteryName = "Euromillions",
                numbers = generatedNumbers["Euromillions"] ?: emptyList(),
                description = "5 Main Numbers (1-50) + 2 Lucky Stars (1-12)",
                onGenerate = { onGenerateSingle("Euromillions") }
            )
            Spacer(modifier = Modifier.height(16.dp))
            GeneratedLotteryCard(
                lotteryName = "Lotto",
                numbers = generatedNumbers["Lotto"] ?: emptyList(),
                description = "6 Numbers (1-59)",
                onGenerate = { onGenerateSingle("Lotto") },
                isUkNationalLottery = true
            )
            Spacer(modifier = Modifier.height(32.dp))
            QuickActions(onGenerateAll = onGenerateAll, onClearAll = onClearAll)
            Spacer(modifier = Modifier.height(32.dp))
            DisclaimerText()
            CopyrightText()
        }
    }
}

@Composable
fun GeneratedLotteryCard(
    lotteryName: String,
    numbers: List<Int>,
    description: String,
    onGenerate: () -> Unit,
    isUkNationalLottery: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(lotteryName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = White)
            Text(description, fontSize = 12.sp, color = SubTextColor)
            Spacer(modifier = Modifier.height(16.dp))
            when (lotteryName) {
                "Set for Life" -> {
                    Text("Main Numbers:", fontSize = 14.sp, color = TextColor)
                    NumberRow(numbers.take(5), MainNumberPurple)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Life Ball:", fontSize = 14.sp, color = TextColor)
                    NumberRow(numbers.takeLast(1), SpecialNumberOrange)
                }
                "Euromillions" -> {
                    Text("Main Numbers:", fontSize = 14.sp, color = TextColor)
                    NumberRow(numbers.take(5), MainNumberPurple)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Lucky Stars:", fontSize = 14.sp, color = TextColor)
                    NumberRow(numbers.takeLast(2), SpecialNumberOrange)
                }
                else -> {
                    Text(if (isUkNationalLottery) "UK National Lottery" else "Your Numbers:", fontSize = 14.sp, color = TextColor)
                    NumberRow(numbers, MainNumberPurple)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onGenerate,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AppPurple)
            ) {
                Text("GENERATE NUMBERS")
            }
        }
    }
}

@Composable
fun LotteryCard(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    shortDescription: String,
    longDescription: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.size(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = White)
                Text(shortDescription, fontSize = 14.sp, color = SubTextColor)
                Spacer(modifier = Modifier.height(8.dp))
                Text(longDescription, fontSize = 14.sp, color = TextColor)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Go to $title",
                tint = White
            )
        }
    }
}

@Composable
fun QuickActions(onGenerateAll: () -> Unit, onClearAll: () -> Unit) {
    Column {
        Text("Quick Actions", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = White)
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onGenerateAll,
                modifier = Modifier.weight(1f).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppPurple),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("GENERATE ALL", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onClearAll,
                modifier = Modifier.weight(1f).height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkGray),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("CLEAR ALL", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun DefaultPreview() {
    MyLottoGenieTheme {
        AppNavigator()
    }
}
