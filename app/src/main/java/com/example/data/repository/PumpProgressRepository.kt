package com.example.data.repository

import com.example.data.local.AppPreferenceEntity
import com.example.data.local.ChecklistStateEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.PumpProgressDao
import com.example.data.local.QuizAttemptEntity
import kotlinx.coroutines.flow.Flow

class PumpProgressRepository(private val dao: PumpProgressDao) {
    val lessonProgress: Flow<List<LessonProgressEntity>> = dao.observeLessonProgress()
    val quizAttempts: Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()
    val checklistStates: Flow<List<ChecklistStateEntity>> = dao.observeChecklistStates()
    val darkModePreference: Flow<String?> = dao.observePreference(KEY_DARK_MODE)

    suspend fun toggleLessonCompleted(lessonId: String) {
        val current = dao.getLessonProgress(lessonId)
        val updated = (current ?: LessonProgressEntity(lessonId = lessonId)).copy(
            isCompleted = !(current?.isCompleted ?: false),
            lastOpenedAt = System.currentTimeMillis(),
        )
        dao.upsertLessonProgress(updated)
    }

    suspend fun toggleLessonBookmarked(lessonId: String) {
        val current = dao.getLessonProgress(lessonId)
        val updated = (current ?: LessonProgressEntity(lessonId = lessonId)).copy(
            isBookmarked = !(current?.isBookmarked ?: false),
            lastOpenedAt = System.currentTimeMillis(),
        )
        dao.upsertLessonProgress(updated)
    }

    suspend fun markLessonOpened(lessonId: String) {
        val current = dao.getLessonProgress(lessonId)
        val updated = (current ?: LessonProgressEntity(lessonId = lessonId)).copy(
            lastOpenedAt = System.currentTimeMillis(),
        )
        dao.upsertLessonProgress(updated)
    }

    suspend fun saveQuizAttempt(score: Int, totalQuestions: Int) {
        dao.insertQuizAttempt(QuizAttemptEntity(score = score, totalQuestions = totalQuestions))
    }

    suspend fun setChecklistItem(itemKey: String, isChecked: Boolean) {
        dao.upsertChecklistState(ChecklistStateEntity(itemKey = itemKey, isChecked = isChecked))
    }

    suspend fun setDarkMode(mode: String) {
        dao.upsertPreference(AppPreferenceEntity(key = KEY_DARK_MODE, value = mode))
    }

    suspend fun resetAllProgress() {
        dao.clearLessonProgress()
        dao.clearQuizAttempts()
        dao.clearChecklistStates()
    }

    companion object {
        const val KEY_DARK_MODE = "dark_mode_setting" // "system", "light", "dark"
    }
}
