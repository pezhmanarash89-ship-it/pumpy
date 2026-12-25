package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PumpProgressDao {
    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(entity: LessonProgressEntity)

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity?

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC LIMIT 20")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearQuizAttempts()

    @Query("SELECT * FROM checklist_states")
    fun observeChecklistStates(): Flow<List<ChecklistStateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChecklistState(state: ChecklistStateEntity)

    @Query("DELETE FROM checklist_states")
    suspend fun clearChecklistStates()

    @Query("SELECT value FROM app_preferences WHERE `key` = :key LIMIT 1")
    fun observePreference(key: String): Flow<String?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreference(pref: AppPreferenceEntity)
}
