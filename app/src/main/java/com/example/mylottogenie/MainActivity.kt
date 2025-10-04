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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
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
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import java.time.ZonedDateTime
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalTime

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

val allLotteries = listOf(
    "Set for Life",
    "Euromillions",
    "Lotto",
    "Thunderball",
    "Lotto HotPicks",
    "EuroMillions HotPicks"
)

@Composable
fun AppNavigator() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            LottoApp(navController = navController)
        }
        composable("details/{lotteryName}") { backStackEntry ->
            val lotteryName = backStackEntry.arguments?.getString("lotteryName") ?: ""
            DetailsPagerScreen(
                navController = navController,
                lotteries = allLotteries,
                initialPage = allLotteries.indexOf(lotteryName)
            )
        }
        composable("about") {
            AboutScreen(navController = navController)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DetailsPagerScreen(
    navController: NavController,
    lotteries: List<String>,
    initialPage: Int
) {
    val pageCount = Int.MAX_VALUE
    val startIndex = (pageCount / 2) - ((pageCount / 2) % lotteries.size) + initialPage
    val pagerState = rememberPagerState(initialPage = startIndex, pageCount = { pageCount })
    var showBuyMeACoffeeDialog by remember { mutableStateOf(false) }
    var backPressHandled by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    val actualCurrentPage = pagerState.currentPage % lotteries.size
                    Text(
                        lotteries[actualCurrentPage],
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (!backPressHandled) {
                            backPressHandled = true
                            navController.popBackStack()
                        }
                    }) {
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
                shape = CircleShape,
                containerColor = GreenishCyan,
                contentColor = Black
            ) {
                Icon(Icons.Default.Coffee, contentDescription = "Buy Me a Coffee")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            HorizontalPager(
                state = pagerState,
            ) { page ->
                val actualPage = page % lotteries.size
                DetailsScreen(
                    lotteryName = lotteries[actualPage],
                    navController = navController
                )
            }
            if (showBuyMeACoffeeDialog) {
                BuyMeACoffeeOverlay(onDismiss = { showBuyMeACoffeeDialog = false })
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LottoApp(navController: NavController) {
    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()
    var showBuyMeACoffeeDialog by remember { mutableStateOf(false) }
    var currentTime by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            val formatter = DateTimeFormatter.ofPattern("EEEE, HH:mm", Locale.getDefault())
            currentTime = ZonedDateTime.now().format(formatter)
            delay(1000)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Lottery Number Generator",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = currentTime,
                            fontSize = 14.sp,
                            color = Color.LightGray
                        )
                    }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Black,
                titleContentColor = White
            )
        )
    },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showBuyMeACoffeeDialog = true },
                shape = CircleShape,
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
                        1 -> HistoryScreen(navController)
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
    val paypalUrl = "https://www.paypal.com/qrcodes/p2pqrc/ESZLVV5QEGCAY"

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AppPurple)
                    ) { Text("CANCEL") }
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(paypalUrl))
                            context.startActivity(intent)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AppPurple)
                    ) { Text("PAYPAL") }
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
            navController = navController,
            generatedNumbers = generatedNumbers,
            onGenerateAll = {
                generatedNumbers = mapOf(
                    "Set for Life" to NumberGenerator.generateNumbers("Set for Life"),
                    "Euromillions" to NumberGenerator.generateNumbers("Euromillions"),
                    "Lotto" to NumberGenerator.generateNumbers("Lotto"),
                    "Thunderball" to NumberGenerator.generateNumbers("Thunderball"),
                    "Lotto HotPicks" to NumberGenerator.generateNumbers("Lotto HotPicks"),
                    "EuroMillions HotPicks" to NumberGenerator.generateNumbers("EuroMillions HotPicks")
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
                "Lotto" to NumberGenerator.generateNumbers("Lotto"),
                "Thunderball" to NumberGenerator.generateNumbers("Thunderball"),
                "Lotto HotPicks" to NumberGenerator.generateNumbers("Lotto HotPicks"),
                "EuroMillions HotPicks" to NumberGenerator.generateNumbers("EuroMillions HotPicks")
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
    var setForLifeCountdown by remember { mutableStateOf("") }
    var euromillionsCountdown by remember { mutableStateOf("") }
    var lottoCountdown by remember { mutableStateOf("") }
    var thunderballCountdown by remember { mutableStateOf("") }
    var lottoHotPicksCountdown by remember { mutableStateOf("") }
    var euroMillionsHotPicksCountdown by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            setForLifeCountdown = calculateCountdown("Set for Life")
            euromillionsCountdown = calculateCountdown("Euromillions")
            lottoCountdown = calculateCountdown("Lotto")
            thunderballCountdown = calculateCountdown("Thunderball")
            lottoHotPicksCountdown = calculateCountdown("Lotto HotPicks")
            euroMillionsHotPicksCountdown = calculateCountdown("EuroMillions HotPicks")
            delay(1000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        LotteryCard(
            icon = Icons.Default.DateRange,
            iconColor = SetForLifeIconGreen,
            title = "Set for Life",
            shortDescription = "5 numbers + Life Ball",
            longDescription = "Pick 5 numbers from 1-47 and 1 Life Ball from 1-10. Win £10,000 every month for 30 years!",
            countdown = setForLifeCountdown,
            onClick = { navController.navigate("details/Set for Life") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        LotteryCard(
            icon = Icons.Default.Star,
            iconColor = EuromillionsIconBlue,
            title = "Euromillions",
            shortDescription = "5 numbers + 2 Lucky Stars",
            longDescription = "Choose 5 numbers from 1-50 and 2 Lucky Stars from 1-12. Europe's biggest lottery!",
            countdown = euromillionsCountdown,
            onClick = { navController.navigate("details/Euromillions") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        LotteryCard(
            icon = Icons.Filled.Casino,
            iconColor = LottoIconPurple,
            title = "Lotto",
            shortDescription = "6 numbers",
            longDescription = "Select 6 numbers from 1-59. The UK's original National Lottery game since 1994.",
            countdown = lottoCountdown,
            onClick = { navController.navigate("details/Lotto") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        LotteryCard(
            icon = Icons.Default.Bolt,
            iconColor = ThunderballIconYellow,
            title = "Thunderball",
            shortDescription = "5 numbers + Thunderball",
            longDescription = "Pick 5 numbers from 1-39 and 1 Thunderball from 1-14. Top prize of £500,000!",
            countdown = thunderballCountdown,
            onClick = { navController.navigate("details/Thunderball") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        LotteryCard(
            icon = Icons.Default.LocalFireDepartment,
            iconColor = HotPicksIconRed,
            title = "Lotto HotPicks",
            shortDescription = "Pick 5 numbers",
            longDescription = "Choose 5 numbers from 1-59. Uses the main Lotto draw. Match all 5 to win £350,000!",
            countdown = lottoHotPicksCountdown,
            onClick = { navController.navigate("details/Lotto HotPicks") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        LotteryCard(
            icon = Icons.Default.LocalFireDepartment,
            iconColor = HotPicksIconDarkOrange,
            title = "EuroMillions HotPicks",
            shortDescription = "Pick 5 numbers",
            longDescription = "Choose 5 numbers from 1-50. Uses the main EuroMillions draw. Match all 5 to win £1 million!",
            countdown = euroMillionsHotPicksCountdown,
            onClick = { navController.navigate("details/EuroMillions HotPicks") }
        )
        Spacer(modifier = Modifier.height(32.dp))
        QuickActions(onGenerateAll = onGenerateAll, onClearAll = {})
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun GeneratedNumbersScreen(
    navController: NavController,
    generatedNumbers: Map<String, List<Int>>,
    onGenerateAll: () -> Unit,
    onClearAll: () -> Unit,
    onGenerateSingle: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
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
        Spacer(modifier = Modifier.height(16.dp))
        GeneratedLotteryCard(
            lotteryName = "Thunderball",
            numbers = generatedNumbers["Thunderball"] ?: emptyList(),
            description = "5 Main Numbers (1-39) + 1 Thunderball (1-14)",
            onGenerate = { onGenerateSingle("Thunderball") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        GeneratedLotteryCard(
            lotteryName = "Lotto HotPicks",
            numbers = generatedNumbers["Lotto HotPicks"] ?: emptyList(),
            description = "5 Numbers (1-59)",
            onGenerate = { onGenerateSingle("Lotto HotPicks") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        GeneratedLotteryCard(
            lotteryName = "EuroMillions HotPicks",
            numbers = generatedNumbers["EuroMillions HotPicks"] ?: emptyList(),
            description = "5 Numbers (1-50)",
            onGenerate = { onGenerateSingle("EuroMillions HotPicks") }
        )
        Spacer(modifier = Modifier.height(32.dp))
        QuickActions(onGenerateAll = onGenerateAll, onClearAll = onClearAll)
        Spacer(modifier = Modifier.height(32.dp))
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
                "Thunderball" -> {
                    Text("Main Numbers:", fontSize = 14.sp, color = TextColor)
                    NumberRow(numbers.take(5), MainNumberPurple)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Thunderball:", fontSize = 14.sp, color = TextColor)
                    NumberRow(numbers.takeLast(1), SpecialNumberOrange)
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
    countdown: String,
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
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.size(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = White)
                Text(shortDescription, fontSize = 14.sp, color = SubTextColor)
                Spacer(modifier = Modifier.height(8.dp))
                Text(longDescription, fontSize = 14.sp, color = TextColor)
                Spacer(modifier = Modifier.height(8.dp))
                Text(countdown, fontSize = 12.sp, color = Color.LightGray, fontWeight = FontWeight.Bold)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Go to $title",
                tint = White
            )
        }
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
                val seconds = duration.toMillis() / 1000 % 60

                return "Next draw in: ${days}d ${hours}h ${minutes}m ${seconds}s"
            }
        }
        nextDrawDate = nextDrawDate.plusDays(1)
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
