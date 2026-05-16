package com.dma.studentapplication

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dma.studentapplication.model.Question
import com.dma.studentapplication.model.QuestionList
import com.dma.studentapplication.model.QuestionResult
import com.dma.studentapplication.model.QuizDatabase
import com.dma.studentapplication.model.QuizHistory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val db = QuizDatabase.getDatabase(application)
    private val quizDao = db.quizDao()

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    val history = quizDao.getAllHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val json = Json { ignoreUnknownKeys = true }

    fun loadQuestions(topicName: String) {
        val fileName = when (topicName) {
            "Activity and Intents" -> "activity_&_intent.json"
            "Jetpack Compose" -> "jetpack_compose.json"
            "Kotlin" -> "kotlin.json"
            "Viewmodel" -> "viewmodel_&_room.json"
            "Planes" -> "planes.json"
            "Trains" -> "trains.json"
            else -> "kotlin.json"
        }

        try {
            val jsonString = getApplication<Application>().assets.open(fileName).bufferedReader().use { it.readText() }
            val questionList = json.decodeFromString<QuestionList>(jsonString)
            
            val selectedQuestions = questionList.questions.shuffled().take(10)
            
            _uiState.update {
                it.copy(
                    currentTopic = topicName,
                    questions = selectedQuestions,
                    userAnswers = emptyList(),
                    currentQuestionIndex = 0,
                    score = 0,
                    isQuizFinished = false
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun submitAnswer(answerIndex: Int) {
        _uiState.update { currentState ->
            if (currentState.questions.isEmpty() || currentState.isQuizFinished) return@update currentState
            
            val isCorrect = answerIndex == currentState.questions[currentState.currentQuestionIndex].correctAnswerIndex
            val newScore = if (isCorrect) currentState.score + 1 else currentState.score
            val newUserAnswers = currentState.userAnswers + answerIndex
            val nextIndex = currentState.currentQuestionIndex + 1

            if (nextIndex < currentState.questions.size) {
                currentState.copy(
                    currentQuestionIndex = nextIndex,
                    score = newScore,
                    userAnswers = newUserAnswers
                )
            } else {
                val finishedState = currentState.copy(
                    score = newScore,
                    userAnswers = newUserAnswers,
                    isQuizFinished = true
                )
                saveToHistory(finishedState)
                finishedState
            }
        }
    }

    private fun saveToHistory(state: QuizUiState) {
        viewModelScope.launch {
            val results = state.questions.mapIndexed { index, question ->
                QuestionResult(
                    questionText = question.questionText,
                    options = question.options,
                    correctAnswerIndex = question.correctAnswerIndex,
                    userAnswerIndex = state.userAnswers[index]
                )
            }
            val historyEntry = QuizHistory(
                topic = state.currentTopic,
                date = System.currentTimeMillis(),
                score = state.score,
                totalQuestions = state.questions.size,
                questionsJson = json.encodeToString(results)
            )
            quizDao.insertQuizHistory(historyEntry)
        }
    }

    fun resetQuiz() {
        _uiState.update { QuizUiState() }
    }
}

data class QuizUiState(
    val currentTopic: String = "",
    val questions: List<Question> = emptyList(),
    val userAnswers: List<Int> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val isQuizFinished: Boolean = false
)
