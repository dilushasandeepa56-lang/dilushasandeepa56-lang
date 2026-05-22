package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.api.GeminiService
import com.example.data.*
import com.example.ui.*
import com.example.ui.theme.*

enum class StudyTab {
    Quiz, Kanji, Create
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Core dependency setup
        val database = JapaneseDatabase.getDatabase(applicationContext)
        val repository = JapaneseRepository(database.japaneseDao())
        val geminiService = GeminiService()
        
        setContent {
            MyApplicationTheme {
                val viewModel: JapaneseViewModel by viewModels {
                    JapaneseViewModelFactory(repository, geminiService)
                }

                JapaneseStudyApp(viewModel)
            }
        }
    }
}

// Custom Natural Tones Design Theme Palette remaps
val SakuraRed = ForestGreen
val SakuraPink = TerracottaRed
val InkBlack = NaturalBeige
val MidnightGrey = LinenGray
val SlateCarbon = PebbleGrey
val GoldLacquer = NaturalGold


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JapaneseStudyApp(viewModel: JapaneseViewModel) {
    val context = LocalContext.current
    val currentTab = remember { mutableStateOf(StudyTab.Quiz) }
    
    val isSeeded by viewModel.isSeeded.collectAsStateWithLifecycle()
    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()

    // Handle incoming messages gracefully with toast
    LaunchedEffect(uiMessage) {
        uiMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearUiMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = InkBlack,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Small terracotta sun accent to symbolize Japan in organic tone
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(RoundedCornerShape(50))
                                .background(TerracottaRed)
                        )
                        Text(
                            text = "Nihongo Study",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = EarthyBark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightGrey
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MidnightGrey,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = currentTab.value == StudyTab.Quiz,
                    onClick = { currentTab.value = StudyTab.Quiz },
                    icon = { Text("📝", fontSize = 18.sp) },
                    label = { Text("Quiz (අභ්‍යාස)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ForestGreen,
                        selectedTextColor = ForestGreen,
                        indicatorColor = MossPistachio,
                        unselectedIconColor = SageClay,
                        unselectedTextColor = SageClay
                    ),
                    modifier = Modifier.testTag("quiz_tab")
                )
                NavigationBarItem(
                    selected = currentTab.value == StudyTab.Kanji,
                    onClick = { currentTab.value = StudyTab.Kanji },
                    icon = { Text("🎴", fontSize = 18.sp) },
                    label = { Text("Kanji (කන්ජි)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ForestGreen,
                        selectedTextColor = ForestGreen,
                        indicatorColor = MossPistachio,
                        unselectedIconColor = SageClay,
                        unselectedTextColor = SageClay
                    ),
                    modifier = Modifier.testTag("kanji_tab")
                )
                NavigationBarItem(
                    selected = currentTab.value == StudyTab.Create,
                    onClick = { currentTab.value = StudyTab.Create },
                    icon = { Text("➕", fontSize = 18.sp) },
                    label = { Text("Add / AI (ඇතුලත් කරන්න)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ForestGreen,
                        selectedTextColor = ForestGreen,
                        indicatorColor = MossPistachio,
                        unselectedIconColor = SageClay,
                        unselectedTextColor = SageClay
                    ),
                    modifier = Modifier.testTag("upload_tab")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!isSeeded) {
                // Beautiful loading pre-seeding state
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = ForestGreen)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "ජපන් පාඩම් දත්ත සකසමින් පවතී...\n(Initializing Japanese study material...)",
                        textAlign = TextAlign.Center,
                        color = SageClay,
                        fontSize = 14.sp
                    )
                }
            } else {
                AnimatedContent(
                    targetState = currentTab.value,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                    },
                    label = "tab_animation"
                ) { targetState ->
                    when (targetState) {
                        StudyTab.Quiz -> QuizScreen(viewModel)
                        StudyTab.Kanji -> KanjiScreen(viewModel)
                        StudyTab.Create -> AddContentScreen(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun QuizScreen(viewModel: JapaneseViewModel) {
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val score by viewModel.score.collectAsStateWithLifecycle()
    val index by viewModel.quizIndex.collectAsStateWithLifecycle()
    val totalUnderCategory by viewModel.totalQuestionsInQuiz.collectAsStateWithLifecycle()
    val currentCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

    val aiExplanations by viewModel.aiExplanation.collectAsStateWithLifecycle()
    val isExplainingLoading by viewModel.isExplainingLoading.collectAsStateWithLifecycle()

    val categories = listOf("All", "Hiragana & Katakana", "N5 Kanji", "N5 Vocabulary", "Basic Grammar", "My Questions")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Horizontal Scroll list of study categories
        item {
            Text(
                text = "පාඩම් වර්ගය තෝරන්න (Select Study Category):",
                color = EarthyBark,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { category ->
                    val isSelected = currentCategory == category
                    val activeBg = if (isSelected) ForestGreen else LinenGray
                    val activeBorder = if (isSelected) ForestGreen else PebbleGrey
                    val activeText = if (isSelected) Color.White else SageClay

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                width = 1.dp,
                                color = activeBorder,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .background(activeBg)
                            .clickable { viewModel.setCategory(category) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = when (category) {
                                "All" -> "සියල්ල"
                                "Hiragana & Katakana" -> "හෝඩිය (Kana)"
                                "N5 Kanji" -> "කන්ජි (Kanji)"
                                "N5 Vocabulary" -> "වචන (Vocab)"
                                "Basic Grammar" -> "ව්‍යාකරණ (Grammar)"
                                "My Questions" -> "මගේ ප්‍රශ්න (Custom)"
                                else -> category
                            },
                            color = activeText,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Score Card View
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightGrey),
                border = BorderStroke(1.dp, SlateCarbon),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ලකුණු ප්‍රමාණය (Your Score)",
                            fontSize = 11.sp,
                            color = SageClay
                        )
                        Text(
                            text = "$score / ${if (totalUnderCategory > 0) totalUnderCategory else 0}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldLacquer
                        )
                    }
                    Button(
                        onClick = { viewModel.resetQuiz() },
                        colors = ButtonDefaults.buttonColors(containerColor = SageClay),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Restart", tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("නැවත", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }

        // Active State Dispatch
        when (val state = quizState) {
            QuizState.Idle -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "🌸",
                            fontSize = 48.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "මෙම පාඩම් කාණ්ඩයේ ප්‍රශ්න කිසිවක් නැත.\nකරුණාකර නව ප්‍රශ්න ඇතුලත් කරන්න!",
                            color = SageClay,
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )
                    }
                }
            }
            is QuizState.Active -> {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Question Header Progress Indicator
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "ප්‍රශ්නය ${index + 1} of $totalUnderCategory",
                                fontSize = 12.sp,
                                color = TerracottaRed,
                                fontWeight = FontWeight.Bold
                            )
                            if (state.question.isCustom) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MossPistachio)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Uploaded", color = ForestGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Question card display
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MidnightGrey),
                            border = BorderStroke(1.dp, SlateCarbon),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = state.question.questionText,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EarthyBark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Four vertical option items
                        val options = listOf(
                            "A" to state.question.optionA,
                            "B" to state.question.optionB,
                            "C" to state.question.optionC,
                            "D" to state.question.optionD
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            options.forEach { (optionKey, optionVal) ->
                                val isSelected = state.selectedOption == optionKey
                                val isCorrectOption = optionKey == state.question.correctOption
                                val showResults = state.selectedOption != null

                                val cardBgColor = when {
                                    showResults && isCorrectOption -> SoftEmerald.copy(alpha = 0.25f)
                                    showResults && isSelected && !isCorrectOption -> SoftCrimson.copy(alpha = 0.25f)
                                    else -> MidnightGrey
                                }

                                val cardBorderColor = when {
                                    showResults && isCorrectOption -> SoftEmerald
                                    showResults && isSelected && !isCorrectOption -> SoftCrimson
                                    else -> SlateCarbon
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(1.dp, cardBorderColor, RoundedCornerShape(8.dp))
                                        .background(cardBgColor)
                                        .clickable(enabled = !showResults) {
                                            viewModel.submitAnswer(optionKey)
                                        }
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(if (isSelected) SakuraRed else SlateCarbon),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = optionKey,
                                                    fontSize = 12.sp,
                                                    color = if (isSelected) Color.White else EarthyBark,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = optionVal,
                                                fontSize = 14.sp,
                                                color = EarthyBark
                                            )
                                        }

                                        if (showResults) {
                                            when {
                                                isCorrectOption -> {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = "Correct",
                                                        tint = SoftEmerald,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                isSelected -> {
                                                    Icon(
                                                        Icons.Default.Close,
                                                        contentDescription = "Incorrect",
                                                        tint = SoftCrimson,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Detailed Answer Explanations + Gemini AI integration
                        if (state.showExplanation) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = SlateCarbon.copy(alpha = 0.5f)),
                                border = BorderStroke(1.dp, SlateCarbon),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.Info, contentDescription = "Info", tint = TerracottaRed)
                                        Text("පිළිතුරේ පැහැදිලි කිරීම (Explanation):", color = TerracottaRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                    Text(
                                        text = state.question.explanation,
                                        fontSize = 13.sp,
                                        color = EarthyBark
                                    )

                                    Divider(color = SlateCarbon, modifier = Modifier.padding(vertical = 4.dp))

                                    // Gemini Explainer Component
                                    if (aiExplanations == null) {
                                        Button(
                                            onClick = { viewModel.askGeminiForExplanation() },
                                            colors = ButtonDefaults.buttonColors(containerColor = SakuraRed),
                                            shape = RoundedCornerShape(6.dp),
                                            enabled = !isExplainingLoading,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("ask_ai_button")
                                        ) {
                                            if (isExplainingLoading) {
                                                Row(
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text("AI ගුරුතුමා පිළිතුර පැහැදිලි කරයි...", color = Color.White, fontSize = 12.sp)
                                                }
                                            } else {
                                                Row(
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Default.Star, contentDescription = "Gemini", tint = Color.White, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Gemini AI එකෙන් සිංහල පැහැදිලි කිරීමක් ගන්න 🤖", color = Color.White, fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    } else {
                                        // Gorgeous Gemini markdown rendering layout
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MossPistachio)
                                                .border(1.dp, ForestGreen.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                                .padding(12.dp)
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(Icons.Default.Star, contentDescription = "Gemini", tint = ForestGreen, modifier = Modifier.size(16.dp))
                                                    Text("Gemini AI Explanation SENSEI:", color = ForestGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                }
                                                Text(
                                                    text = aiExplanations!!,
                                                    color = EarthyBark,
                                                    fontSize = 13.sp,
                                                    lineHeight = 18.sp
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // Next Button
                                    Button(
                                        onClick = { viewModel.nextQuestion() },
                                        colors = ButtonDefaults.buttonColors(containerColor = SoftEmerald),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("next_question_button")
                                    ) {
                                        Text("ඊළඟ ප්‍රශ්නය (Next Question) ➡️", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            QuizState.Completed -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MidnightGrey),
                        border = BorderStroke(1.dp, SlateCarbon),
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                Icons.Default.Star, 
                                contentDescription = "Victory", 
                                modifier = Modifier.size(72.dp), 
                                tint = GoldLacquer
                            )
                            Text(
                                text = "සියලුම ප්‍රශ්න අවසන්! 🎉\n(Quiz Completed!)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = EarthyBark,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "ඔබේ ලකුණ (Your final score):\n$score / $totalUnderCategory",
                                color = TerracottaRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { viewModel.resetQuiz() },
                                colors = ButtonDefaults.buttonColors(containerColor = SakuraRed),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Text("නැවත කරන්න (Try Again)", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KanjiScreen(viewModel: JapaneseViewModel) {
    val kanjiList by viewModel.allKanji.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }

    val filteredKanji = remember(searchQuery, kanjiList) {
        if (searchQuery.trim().isEmpty()) {
            kanjiList
        } else {
            val q = searchQuery.lowercase().trim()
            kanjiList.filter {
                it.kanji.contains(q) || 
                it.meaning.lowercase().contains(q) || 
                it.sinhalaMeaning.lowercase().contains(q) || 
                it.onyomi.lowercase().contains(q) || 
                it.kunyomi.lowercase().contains(q)
            }
        }
    }

    Scaffold(
        containerColor = InkBlack,
        topBar = {
            // Elegant search input embedded in Scaffold top
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightGrey)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("කන්ජි හෝ අර්ථය සොයන්න (Search Kanji)...", fontSize = 13.sp, color = SageClay) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon", tint = SageClay) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = SageClay)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = EarthyBark,
                        unfocusedTextColor = EarthyBark,
                        focusedBorderColor = SakuraRed,
                        unfocusedBorderColor = SlateCarbon
                    ),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_kanji_input")
                )
            }
        }
    ) { innerPadding ->
        if (filteredKanji.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("📚", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "ඔබ සොයන කන්ජි අක්ෂර හමු වූයේ නැත.\n(No Kanji matches your search.)",
                    color = SageClay,
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp
                )
            }
        } else {
            // Beautiful standard M3 Grid displaying traditional Japanese Kanji study flip cards
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                items(filteredKanji, key = { it.id }) { kanjiItem ->
                    KanjiCardItem(
                        kanjiItem = kanjiItem,
                        onToggleMastered = { viewModel.toggleKanjiMastered(kanjiItem) },
                        onDelete = { viewModel.deleteKanji(kanjiItem) }
                    )
                }
            }
        }
    }
}

@Composable
fun KanjiCardItem(
    kanjiItem: KanjiItem,
    onToggleMastered: () -> Unit,
    onDelete: () -> Unit
) {
    var isFlipped by remember { mutableStateOf(false) }

    // Flip rotation animations
    val rotationY by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "rotation_flip"
    )

    Card(
        border = BorderStroke(
            1.dp, 
            if (kanjiItem.isMastered) GoldLacquer else SlateCarbon
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (kanjiItem.isMastered) SlateCarbon.copy(alpha = 0.5f) else MidnightGrey
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clickable { isFlipped = !isFlipped }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Check state and render FRONT or BACK
            if (rotationY < 90f) {
                // FRONT SIDE: Big beautiful Kanji character, main English & Sinhala meaning
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(SakuraRed.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(kanjiItem.grade, color = SakuraRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            // Master/Star stamp
                            IconButton(
                                onClick = { onToggleMastered() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Master",
                                    tint = if (kanjiItem.isMastered) GoldLacquer else SageClay.copy(alpha = 0.5f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            // Delete button if custom grade or when Curator wishes to purge
                            if (kanjiItem.grade == "Custom") {
                                IconButton(
                                    onClick = { onDelete() },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete card",
                                        tint = SoftCrimson,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Large Kanji Character
                    Text(
                        text = kanjiItem.kanji,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = EarthyBark,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    // English with Sinhala translation below
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = kanjiItem.meaning,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TerracottaRed,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = kanjiItem.sinhalaMeaning,
                            fontSize = 11.sp,
                            color = EarthyBark,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }

                    Text("Tap to reveal 🔄", fontSize = 9.sp, color = SageClay)
                }
            } else {
                // BACK SIDE: Readings, translations, interactive sentence examples (reflected)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                        .background(InkBlack.copy(alpha = 0.1f)),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "📖 Readings & Examples",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Onyomi (චීන):", fontSize = 9.sp, color = SageClay)
                            Text(kanjiItem.onyomi, fontSize = 9.sp, color = EarthyBark, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Kunyomi (ජපන්):", fontSize = 9.sp, color = SageClay)
                            Text(kanjiItem.kunyomi, fontSize = 9.sp, color = EarthyBark, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Scrolling or multiline examples
                    Column(modifier = Modifier.weight(1f).padding(vertical = 2.dp)) {
                        Text("උදාහරණ (Examples):", fontSize = 8.sp, color = SageClay)
                        Text(
                            text = kanjiItem.examples,
                            fontSize = 9.sp,
                            color = EarthyBark,
                            lineHeight = 11.sp,
                            modifier = Modifier.verticalScroll(rememberScrollState())
                        )
                    }

                    Text(
                        text = "Close Card 🔄",
                        fontSize = 8.sp,
                        color = SageClay,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun AddContentScreen(viewModel: JapaneseViewModel) {
    var activeSubTab by remember { mutableStateOf(0) } // 0 = Manual Quiz, 1 = Manual Kanji, 2 = AI Generate

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "නව אභ්‍යාස ඇතුලත් කරන්න (Add / Generate Practice):",
            color = EarthyBark,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        // Custom Secondary slide tabs
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = MidnightGrey,
            contentColor = ForestGreen,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeSubTab]),
                    color = ForestGreen
                )
            },
            modifier = Modifier.clip(RoundedCornerShape(8.dp))
        ) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text("Quiz (ප්‍රශ්න)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (activeSubTab == 0) ForestGreen else SageClay) }
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = { Text("Kanji (කන්ජි)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (activeSubTab == 1) ForestGreen else SageClay) }
            )
            Tab(
                selected = activeSubTab == 2,
                onClick = { activeSubTab = 2 },
                text = { Text("AI Generator 🤖", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (activeSubTab == 2) ForestGreen else SageClay) }
            )
        }

        // Sub Screen Displays
        Box(modifier = Modifier.weight(1f)) {
            when (activeSubTab) {
                0 -> AddQuizForm(viewModel)
                1 -> AddKanjiForm(viewModel)
                2 -> AiQuestionsForm(viewModel)
            }
        }
    }
}

@Composable
fun AddQuizForm(viewModel: JapaneseViewModel) {
    val context = LocalContext.current
    var questionText by remember { mutableStateOf("") }
    var optionA by remember { mutableStateOf("") }
    var optionB by remember { mutableStateOf("") }
    var optionC by remember { mutableStateOf("") }
    var optionD by remember { mutableStateOf("") }
    var correctOption by remember { mutableStateOf("A") }
    var explanation by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("My Questions") }

    val optionsKey = listOf("A", "B", "C", "D")

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            OutlinedTextField(
                value = questionText,
                onValueChange = { questionText = it },
                label = { Text("ප්‍රශ්නය (Question, e.g. What is the particle wa?)", color = SageClay, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SakuraRed, 
                    unfocusedBorderColor = SlateCarbon,
                    focusedTextColor = EarthyBark,
                    unfocusedTextColor = EarthyBark
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = optionA,
                    onValueChange = { optionA = it },
                    label = { Text("Option A", color = SageClay, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SakuraRed, 
                        unfocusedBorderColor = SlateCarbon,
                        focusedTextColor = EarthyBark,
                        unfocusedTextColor = EarthyBark
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = optionB,
                    onValueChange = { optionB = it },
                    label = { Text("Option B", color = SageClay, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SakuraRed, 
                        unfocusedBorderColor = SlateCarbon,
                        focusedTextColor = EarthyBark,
                        unfocusedTextColor = EarthyBark
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = optionC,
                    onValueChange = { optionC = it },
                    label = { Text("Option C", color = SageClay, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SakuraRed, 
                        unfocusedBorderColor = SlateCarbon,
                        focusedTextColor = EarthyBark,
                        unfocusedTextColor = EarthyBark
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = optionD,
                    onValueChange = { optionD = it },
                    label = { Text("Option D", color = SageClay, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SakuraRed, 
                        unfocusedBorderColor = SlateCarbon,
                        focusedTextColor = EarthyBark,
                        unfocusedTextColor = EarthyBark
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("නිවැරදි පිළිතුර (Select Correct Option):", color = EarthyBark, fontSize = 12.sp)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    optionsKey.forEach { option ->
                        val isSelected = correctOption == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, if (isSelected) SakuraRed else SlateCarbon, RoundedCornerShape(6.dp))
                                .background(if (isSelected) SakuraRed else MidnightGrey)
                                .clickable { correctOption = option }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option, 
                                color = if (isSelected) Color.White else EarthyBark, 
                                fontWeight = FontWeight.Bold, 
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("කාණ්ඩය (Category or Course Title)", color = SageClay) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SakuraRed, 
                    unfocusedBorderColor = SlateCarbon,
                    focusedTextColor = EarthyBark,
                    unfocusedTextColor = EarthyBark
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = explanation,
                onValueChange = { explanation = it },
                label = { Text("පැහැදිලි කිරීම (Explanation for learning)", color = SageClay, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SakuraRed, 
                    unfocusedBorderColor = SlateCarbon,
                    focusedTextColor = EarthyBark,
                    unfocusedTextColor = EarthyBark
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(
                onClick = {
                    if (questionText.trim().isEmpty() || optionA.trim().isEmpty() || optionB.trim().isEmpty()) {
                        Toast.makeText(context, "කරුණාකර ප්‍රශ්නය සහ පිළිතුරු ඇතුලත් කරන්න! (Required fields are empty.)", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.addUserQuestion(
                            questionText = questionText,
                            optionA = optionA,
                            optionB = optionB,
                            optionC = optionC,
                            optionD = optionD,
                            correctOption = correctOption,
                            explanation = explanation,
                            category = category
                        )
                        // reset states
                        questionText = ""
                        optionA = ""
                        optionB = ""
                        optionC = ""
                        optionD = ""
                        explanation = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SakuraRed),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_question_button")
            ) {
                Text("ප්‍රශ්නය සුරකින්න (Save Question) 💾", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AddKanjiForm(viewModel: JapaneseViewModel) {
    val context = LocalContext.current
    var kanji by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }
    var sinhalaMeaning by remember { mutableStateOf("") }
    var onyomi by remember { mutableStateOf("") }
    var kunyomi by remember { mutableStateOf("") }
    var examples by remember { mutableStateOf("") }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            OutlinedTextField(
                value = kanji,
                onValueChange = { kanji = it },
                label = { Text("අක්ෂරය (Kanji Character, e.g. 木)", color = SageClay, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SakuraRed, 
                    unfocusedBorderColor = SlateCarbon,
                    focusedTextColor = EarthyBark,
                    unfocusedTextColor = EarthyBark
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = meaning,
                onValueChange = { meaning = it },
                label = { Text("English Meaning (e.g. Tree)", color = SageClay) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SakuraRed, 
                    unfocusedBorderColor = SlateCarbon,
                    focusedTextColor = EarthyBark,
                    unfocusedTextColor = EarthyBark
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = sinhalaMeaning,
                onValueChange = { sinhalaMeaning = it },
                label = { Text("සිංහල අර්ථය (Sinhala Meaning, e.g. ගස)", color = SageClay) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SakuraRed, 
                    unfocusedBorderColor = SlateCarbon,
                    focusedTextColor = EarthyBark,
                    unfocusedTextColor = EarthyBark
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = onyomi,
                    onValueChange = { onyomi = it },
                    label = { Text("Onyomi (e.g. moku)", color = SageClay, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SakuraRed, 
                        unfocusedBorderColor = SlateCarbon,
                        focusedTextColor = EarthyBark,
                        unfocusedTextColor = EarthyBark
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = kunyomi,
                    onValueChange = { kunyomi = it },
                    label = { Text("Kunyomi (e.g. ki)", color = SageClay, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SakuraRed, 
                        unfocusedBorderColor = SlateCarbon,
                        focusedTextColor = EarthyBark,
                        unfocusedTextColor = EarthyBark
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            OutlinedTextField(
                value = examples,
                onValueChange = { examples = it },
                label = { Text("ක්‍රියාකාරී උදාහරණ (Examples e.g. 木 (ki) - wood)", color = SageClay, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SakuraRed, 
                    unfocusedBorderColor = SlateCarbon,
                    focusedTextColor = EarthyBark,
                    unfocusedTextColor = EarthyBark
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(
                onClick = {
                    if (kanji.trim().isEmpty() || meaning.trim().isEmpty() || sinhalaMeaning.trim().isEmpty()) {
                        Toast.makeText(context, "කරුණාකර සියලුම විස්තර පුරවන්න! (Required fields are blank.)", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.addUserKanji(
                            kanji = kanji,
                            meaning = meaning,
                            sinhalaMeaning = sinhalaMeaning,
                            onyomi = onyomi,
                            kunyomi = kunyomi,
                            examples = examples
                        )
                        // reset fields
                        kanji = ""
                        meaning = ""
                        sinhalaMeaning = ""
                        onyomi = ""
                        kunyomi = ""
                        examples = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SakuraRed),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_kanji_button")
            ) {
                Text("කන්ජි පදය සුරකින්න (Save Kanji Card) 💾", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AiQuestionsForm(viewModel: JapaneseViewModel) {
    var promptTopic by remember { mutableStateOf("") }
    val isGeneratingQuestion by viewModel.isGeneratingQuestion.collectAsStateWithLifecycle()

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateCarbon.copy(alpha = 0.5f)),
            border = BorderStroke(1.dp, SlateCarbon),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = "Gemini", tint = ForestGreen, modifier = Modifier.size(16.dp))
                    Text("Gemini AI ප්‍රශ්න ජනක යන්ත්‍රය (AI Generator):", color = ForestGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Text(
                    text = "ඔබට අවශ්‍ය ඕනෑම ජපන් භාෂාව සම්බන්ධ මාතෘකාවක් ලබා දෙන්න (උදාහරණ: 'N5 Verbs', 'Time and days', 'Ordering foods in Japanese'). Gemini කෘතිම බුද්ධිය මඟින් ඒ සම්බන්ධයෙන් බහුවරණ ප්‍රශ්නයක් සිංහල පැහැදිලි කිරීම සමඟ සකසා ස්වයංක්‍රීයව ඔබගේ මගේ ප්‍රශ්න (Course card) ගොනුවට එකතු කරනු ඇත!",
                    fontSize = 11.sp,
                    color = EarthyBark,
                    lineHeight = 15.sp
                )
            }
        }

        OutlinedTextField(
            value = promptTopic,
            onValueChange = { promptTopic = it },
            placeholder = { Text("උදා: N5 Adjectives (Enter study topic)...", color = SageClay, fontSize = 13.sp) },
            label = { Text("පාඩම / මාතෘකාව (Topic for AI Question)", color = EarthyBark) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SakuraRed,
                unfocusedBorderColor = SlateCarbon,
                focusedTextColor = EarthyBark,
                unfocusedTextColor = EarthyBark
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                viewModel.generateAiQuestion(promptTopic)
                promptTopic = ""
            },
            colors = ButtonDefaults.buttonColors(containerColor = SakuraRed),
            shape = RoundedCornerShape(6.dp),
            enabled = !isGeneratingQuestion,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("generate_ai_question_button")
        ) {
            if (isGeneratingQuestion) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI ප්‍රශ්නය සකසමින් පවතී...", color = Color.White, fontSize = 13.sp)
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Star, contentDescription = "Gemini", tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("කෘතිම බුද්ධියෙන් ප්‍රශ්නයක් හදන්න (Create via AI) ✨", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
