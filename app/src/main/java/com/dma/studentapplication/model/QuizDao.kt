package com.dma.studentapplication.model

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {
    @Insert
    suspend fun insertQuizHistory(history: QuizHistory)

    @Query("SELECT * FROM quiz_history ORDER BY date DESC")
    fun getAllHistory(): Flow<List<QuizHistory>>

    @Query("SELECT * FROM quiz_history WHERE topic = :topic ORDER BY date DESC")
    fun getHistoryByTopic(topic: String): Flow<List<QuizHistory>>
}
