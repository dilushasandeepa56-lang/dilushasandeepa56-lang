package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface JapaneseDao {
    @Query("SELECT * FROM quiz_questions ORDER BY id DESC")
    fun getAllQuestions(): Flow<List<QuizQuestion>>

    @Query("SELECT * FROM quiz_questions WHERE category = :category ORDER BY id DESC")
    fun getQuestionsByCategory(category: String): Flow<List<QuizQuestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuizQuestion): Long

    @Delete
    suspend fun deleteQuestion(question: QuizQuestion)

    @Query("SELECT * FROM kanji_items ORDER BY id DESC")
    fun getAllKanji(): Flow<List<KanjiItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKanji(kanjiItem: KanjiItem): Long

    @Update
    suspend fun updateKanji(kanjiItem: KanjiItem)

    @Delete
    suspend fun deleteKanji(kanjiItem: KanjiItem)
}
