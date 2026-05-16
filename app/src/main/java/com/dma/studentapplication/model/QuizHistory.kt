package com.dma.studentapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "quiz_history")
@Serializable
data class QuizHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topic: String,
    val date: Long,
    val score: Int,
    val totalQuestions: Int,
    val questionsJson: String // Serialized list of QuestionResult
)

@Serializable
data class QuestionResult(
    val questionText: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val userAnswerIndex: Int
)
