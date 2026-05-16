package com.dma.studentapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dma.studentapplication.model.QuestionResult
import com.dma.studentapplication.model.QuizHistory
import com.dma.studentapplication.ui.theme.StudentApplicationTheme
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudentApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StudentApplication()
                }
            }
        }
    }
}

@Composable
fun StudentApplication(viewModel: QuizViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    NavHost(navController = navController, startDestination = "Home") {
        composable("Home") {
            HomeScreen(navController, viewModel)
        }
        composable("Quiz") {
            QuizScreen(navController, viewModel, uiState)
        }
        composable("Summary") {
            SummaryScreen(navController, viewModel, uiState)
        }
        composable("History") {
            HistoryScreen(navController, viewModel)
        }
        composable("HistoryDetail/{historyId}") { backStackEntry ->
            val historyId = backStackEntry.arguments?.getString("historyId")?.toIntOrNull()
            HistoryDetailScreen(navController, viewModel, historyId)
        }
    }
}

val quizTopics = listOf(
    R.string.quiz1,
    R.string.quiz2,
    R.string.quiz3,
    R.string.quiz4,
    R.string.quiz5,
    R.string.quiz6
)

@Composable
fun HomeScreen(navController: NavHostController, viewModel: QuizViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.beige))
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(80.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "QUIZ MASTER",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.Black
                )
                Text(
                    text = "Test your knowledge and grow!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.DarkGray
                )
            }
            IconButton(
                onClick = { navController.navigate("History") },
                modifier = Modifier
                    .size(56.dp)
                    .background(Color.White, CircleShape)
            ) {
                Icon(Icons.Default.History, contentDescription = "History", tint = Color.Black)
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        Text(
            text = stringResource(R.string.quizes_placeholder_1),
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier.align(Alignment.Start),
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            items(quizTopics) { topicRes ->
                val topicName = stringResource(topicRes)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.loadQuestions(topicName)
                            navController.navigate("Quiz")
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colorResource(R.color.blue)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = topicName,
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuizScreen(navController: NavHostController, viewModel: QuizViewModel, uiState: QuizUiState) {
    if (uiState.isQuizFinished) {
        LaunchedEffect(Unit) {
            navController.navigate("Summary") {
                popUpTo("Quiz") { inclusive = true }
            }
        }
    }

    if (uiState.questions.isEmpty()) return

    val currentQuestion = uiState.questions.getOrNull(uiState.currentQuestionIndex) ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.beige))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))
        Text(
            text = uiState.currentTopic,
            style = MaterialTheme.typography.displayMedium,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Question ${uiState.currentQuestionIndex + 1} / 10",
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(24.dp))
        LinearProgressIndicator(
            progress = { (uiState.currentQuestionIndex + 1) / 10f },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape),
            color = colorResource(R.color.orange),
            trackColor = Color.White,
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        Spacer(modifier = Modifier.height(40.dp))

        AnimatedContent(
            targetState = currentQuestion,
            transitionSpec = {
                (slideInHorizontally(animationSpec = tween(400)) { width -> width } + fadeIn()).togetherWith(
                    slideOutHorizontally(animationSpec = tween(400)) { width -> -width } + fadeOut())
            }, label = "QuestionSlide"
        ) { question ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = question.questionText,
                        modifier = Modifier.padding(32.dp),
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 20.sp, lineHeight = 28.sp),
                        textAlign = TextAlign.Center,
                        color = Color.Black
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    question.options.forEachIndexed { index, option ->
                        Button(
                            onClick = { viewModel.submitAnswer(index) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorResource(R.color.blue),
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryScreen(navController: NavHostController, viewModel: QuizViewModel, uiState: QuizUiState) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.beige))
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(top = 60.dp, bottom = 40.dp)
    ) {
        item {
            Text(
                text = "QUIZ COMPLETED!",
                style = MaterialTheme.typography.displayLarge,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
            Surface(
                modifier = Modifier.size(160.dp),
                shape = CircleShape,
                color = colorResource(R.color.orange),
                shadowElevation = 8.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${uiState.score}",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 60.sp),
                            color = Color.White
                        )
                        Text(
                            text = "OUT OF 10",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = when {
                    uiState.score >= 9 -> "EXCELLENT WORK!"
                    uiState.score >= 7 -> "GREAT JOB!"
                    uiState.score >= 5 -> "GOOD EFFORT!"
                    else -> "KEEP PRACTICING!"
                },
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 28.sp),
                color = Color.Black
            )
            Text(
                text = "You scored ${uiState.score} points in the ${uiState.currentTopic} quiz.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.DarkGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "REVIEW ANSWERS",
                style = MaterialTheme.typography.displayMedium,
                color = Color.Black,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        itemsIndexed(uiState.questions) { index, question ->
            val userAnswerIndex = uiState.userAnswers.getOrNull(index)
            val isCorrect = userAnswerIndex == question.correctAnswerIndex
            
            val resultColor = if (isCorrect) colorResource(R.color.green) else colorResource(R.color.red)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "${index + 1}. ${question.questionText}",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val resultText = if (isCorrect) "Correct" else "Incorrect"
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(10.dp),
                            shape = CircleShape,
                            color = resultColor
                        ) {}
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = resultText,
                            style = MaterialTheme.typography.labelLarge,
                            color = resultColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    if (!isCorrect) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Your answer: ${userAnswerIndex?.let { question.options.getOrNull(it) } ?: "No Answer"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                        Text(
                            text = "Correct answer: ${question.options[question.correctAnswerIndex]}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorResource(R.color.green),
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Answer: ${question.options[question.correctAnswerIndex]}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = {
                    viewModel.resetQuiz()
                    navController.navigate("Home") {
                        popUpTo("Home") { inclusive = true }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "TRY ANOTHER QUIZ",
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 18.sp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavHostController, viewModel: QuizViewModel) {
    val history by viewModel.history.collectAsState()
    var selectedTopicFilter by remember { mutableStateOf<String?>(null) }
    
    val topics = history.map { it.topic }.distinct()
    val filteredHistory = if (selectedTopicFilter == null) history else history.filter { it.topic == selectedTopicFilter }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz History", style = MaterialTheme.typography.displayMedium) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorResource(R.color.beige)),
                actions = {
                    var expanded by remember { mutableStateOf(false) }
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text("All Topics") },
                            onClick = { selectedTopicFilter = null; expanded = false }
                        )
                        topics.forEach { topic ->
                            DropdownMenuItem(
                                text = { Text(topic) },
                                onClick = { selectedTopicFilter = topic; expanded = false }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(R.color.beige))
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(filteredHistory) { entry ->
                val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(entry.date))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("HistoryDetail/${entry.id}") },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = entry.topic, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                            Text(text = dateStr, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                        Text(
                            text = "${entry.score} / ${entry.totalQuestions}",
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 24.sp),
                            color = colorResource(R.color.blue)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryDetailScreen(navController: NavHostController, viewModel: QuizViewModel, historyId: Int?) {
    val historyList by viewModel.history.collectAsState()
    val entry = historyList.find { it.id == historyId } ?: return

    val questions = remember(entry) {
        Json.decodeFromString<List<QuestionResult>>(entry.questionsJson)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(entry.topic, style = MaterialTheme.typography.displayMedium) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorResource(R.color.beige))
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(R.color.beige))
                .padding(padding)
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Text(
                    text = "Score: ${entry.score} / ${entry.totalQuestions}",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
            itemsIndexed(questions) { index, question ->
                val isCorrect = question.userAnswerIndex == question.correctAnswerIndex
                val resultColor = if (isCorrect) colorResource(R.color.green) else colorResource(R.color.red)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${index + 1}. ${question.questionText}",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(modifier = Modifier.size(10.dp), shape = CircleShape, color = resultColor) {}
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isCorrect) "Correct" else "Incorrect",
                                style = MaterialTheme.typography.labelLarge,
                                color = resultColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (!isCorrect) {
                            Text(
                                text = "Your answer: ${question.options.getOrNull(question.userAnswerIndex) ?: "N/A"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                            Text(
                                text = "Correct answer: ${question.options[question.correctAnswerIndex]}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colorResource(R.color.green),
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Text(
                                text = "Answer: ${question.options[question.correctAnswerIndex]}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}
