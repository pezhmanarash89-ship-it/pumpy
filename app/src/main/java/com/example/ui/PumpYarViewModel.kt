package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.PumpCurriculumData
import com.example.data.content.PumpQuizAndTroubleshootData
import com.example.data.local.LessonProgressEntity
import com.example.data.local.PumpDatabase
import com.example.data.local.QuizAttemptEntity
import com.example.data.model.LessonCategory
import com.example.data.model.PumpLesson
import com.example.data.model.PumpTypeProfile
import com.example.data.repository.PumpProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val route: String) {
    HOME("home"),
    LESSONS("lessons"),
    TYPES("types"),
    TROUBLESHOOT("troubleshoot"),
    PROFILE("profile"),
}

sealed interface AppOverlay {
    data object None : AppOverlay
    data class LessonDetail(val lessonId: String) : AppOverlay
    data class PumpDetail(val pumpId: String) : AppOverlay
    data object Lab : AppOverlay
    data object Quiz : AppOverlay
}

data class QuizSessionState(
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val isAnswerRevealed: Boolean = false,
    val score: Int = 0,
    val isFinished: Boolean = false,
)

data class PumpYarUiState(
    val activeTab: AppTab = AppTab.HOME,
    val overlay: AppOverlay = AppOverlay.None,
    val searchQuery: String = "",
    val selectedCategory: LessonCategory = LessonCategory.ALL,
    val showBookmarksOnly: Boolean = false,
    val darkModeSetting: String = "dark", // "dark" default matching brand identity, "light" optional
    val progressByLessonId: Map<String, LessonProgressEntity> = emptyMap(),
    val quizAttempts: List<QuizAttemptEntity> = emptyList(),
    val checklistStates: Map<String, Boolean> = emptyMap(),
    val quizSession: QuizSessionState = QuizSessionState(),
) {
    val totalLessons: Int get() = PumpCurriculumData.lessons.size
    val completedCount: Int get() = progressByLessonId.values.count { it.isCompleted }
    val openedCount: Int get() = progressByLessonId.values.count { !it.isCompleted && it.lastOpenedAt > 0L }
    val completionFraction: Float
        get() = if (totalLessons == 0) 0f else completedCount.toFloat() / totalLessons.toFloat()

    val bookmarkedCount: Int get() = progressByLessonId.values.count { it.isBookmarked }
    val bookmarkedLessons: List<PumpLesson>
        get() = PumpCurriculumData.lessons.filter { progressByLessonId[it.id]?.isBookmarked == true }

    val filteredLessons: List<PumpLesson>
        get() {
            val q = searchQuery.trim()
            return PumpCurriculumData.lessons.filter { lesson ->
                val matchesCategory = selectedCategory == LessonCategory.ALL || lesson.category == selectedCategory
                val matchesBookmark = !showBookmarksOnly || (progressByLessonId[lesson.id]?.isBookmarked == true)
                val matchesQuery = q.isEmpty() ||
                    lesson.title.contains(q, ignoreCase = true) ||
                    lesson.category.titleFa.contains(q, ignoreCase = true) ||
                    lesson.subtitle.contains(q, ignoreCase = true) ||
                    lesson.summary.contains(q, ignoreCase = true) ||
                    lesson.sections.any { sec ->
                        sec.heading.contains(q, ignoreCase = true) ||
                            sec.body.contains(q, ignoreCase = true)
                    }
                matchesCategory && matchesBookmark && matchesQuery
            }
        }

    val nextRecommendedLesson: PumpLesson
        get() = PumpCurriculumData.lessons.firstOrNull { lesson ->
            progressByLessonId[lesson.id]?.isCompleted != true
        } ?: PumpCurriculumData.lessons.first()

    val bestQuizScore: QuizAttemptEntity?
        get() = quizAttempts.maxByOrNull { it.score }

    fun lessonProgressFraction(lessonId: String): Float {
        val entity = progressByLessonId[lessonId] ?: return 0f
        return when {
            entity.isCompleted -> 1f
            entity.lastOpenedAt > 0L -> 0.35f
            else -> 0f
        }
    }

    fun selectedLesson(): PumpLesson? = when (val ov = overlay) {
        is AppOverlay.LessonDetail -> PumpCurriculumData.lessons.find { it.id == ov.lessonId }
        else -> null
    }

    fun selectedPump(): PumpTypeProfile? = when (val ov = overlay) {
        is AppOverlay.PumpDetail -> PumpCurriculumData.pumpProfiles.find { it.id == ov.pumpId }
        else -> null
    }
}

class PumpYarViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PumpProgressRepository(PumpDatabase.getInstance(application).progressDao())

    private val _localState = MutableStateFlow(LocalNavState())
    private val _quizSession = MutableStateFlow(QuizSessionState())

    val uiState: StateFlow<PumpYarUiState> = combine(
        _localState,
        repository.lessonProgress,
        repository.quizAttempts,
        repository.checklistStates,
        repository.darkModePreference,
    ) { local, progressList, attempts, checklistList, darkPref ->
        PumpYarUiState(
            activeTab = local.activeTab,
            overlay = local.overlay,
            searchQuery = local.searchQuery,
            selectedCategory = local.selectedCategory,
            showBookmarksOnly = local.showBookmarksOnly,
            darkModeSetting = darkPref ?: "dark",
            progressByLessonId = progressList.associateBy { it.lessonId },
            quizAttempts = attempts,
            checklistStates = checklistList.associate { it.itemKey to it.isChecked },
            quizSession = _quizSession.value,
        )
    }.combine(_quizSession) { state, session ->
        state.copy(quizSession = session)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PumpYarUiState(),
    )

    private data class LocalNavState(
        val activeTab: AppTab = AppTab.HOME,
        val overlay: AppOverlay = AppOverlay.None,
        val searchQuery: String = "",
        val selectedCategory: LessonCategory = LessonCategory.ALL,
        val showBookmarksOnly: Boolean = false,
    )

    fun selectTab(tab: AppTab) {
        _localState.update { it.copy(activeTab = tab, overlay = AppOverlay.None) }
    }

    fun openLesson(lessonId: String) {
        _localState.update { it.copy(overlay = AppOverlay.LessonDetail(lessonId)) }
        viewModelScope.launch { repository.markLessonOpened(lessonId) }
    }

    fun openPumpDetail(pumpId: String) {
        _localState.update { it.copy(overlay = AppOverlay.PumpDetail(pumpId)) }
    }

    fun openLab() {
        _localState.update { it.copy(overlay = AppOverlay.Lab) }
    }

    fun openQuiz() {
        _localState.update { it.copy(overlay = AppOverlay.Quiz) }
    }

    fun closeOverlay() {
        _localState.update { it.copy(overlay = AppOverlay.None) }
    }

    fun updateSearchQuery(query: String) {
        _localState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: LessonCategory) {
        _localState.update { it.copy(selectedCategory = category, showBookmarksOnly = false) }
    }

    fun toggleBookmarksOnly() {
        _localState.update { it.copy(showBookmarksOnly = !it.showBookmarksOnly) }
    }

    fun openBookmarksFilter() {
        _localState.update {
            it.copy(
                activeTab = AppTab.LESSONS,
                overlay = AppOverlay.None,
                selectedCategory = LessonCategory.ALL,
                showBookmarksOnly = true,
            )
        }
    }

    fun toggleLessonCompleted(lessonId: String) {
        viewModelScope.launch { repository.toggleLessonCompleted(lessonId) }
    }

    fun toggleLessonBookmarked(lessonId: String) {
        viewModelScope.launch { repository.toggleLessonBookmarked(lessonId) }
    }

    fun toggleChecklistItem(itemKey: String, isChecked: Boolean) {
        viewModelScope.launch { repository.setChecklistItem(itemKey, isChecked) }
    }

    fun toggleDarkMode() {
        val next = if (uiState.value.darkModeSetting == "light") "dark" else "light"
        viewModelScope.launch { repository.setDarkMode(next) }
    }

    fun selectQuizOption(index: Int) {
        val session = _quizSession.value
        if (session.isAnswerRevealed || session.isFinished) return
        val questions = PumpQuizAndTroubleshootData.quizQuestions
        val currentQ = questions.getOrNull(session.currentIndex) ?: return
        val gainedPoint = if (index == currentQ.correctIndex) 1 else 0
        _quizSession.value = session.copy(
            selectedOption = index,
            isAnswerRevealed = true,
            score = session.score + gainedPoint,
        )
    }

    fun nextQuizQuestion() {
        val session = _quizSession.value
        val questions = PumpQuizAndTroubleshootData.quizQuestions
        if (session.currentIndex + 1 >= questions.size) {
            _quizSession.value = session.copy(isFinished = true)
            viewModelScope.launch {
                repository.saveQuizAttempt(score = session.score, totalQuestions = questions.size)
            }
        } else {
            _quizSession.value = session.copy(
                currentIndex = session.currentIndex + 1,
                selectedOption = null,
                isAnswerRevealed = false,
            )
        }
    }

    fun restartQuiz() {
        _quizSession.value = QuizSessionState()
    }

    fun resetAllProgress() {
        viewModelScope.launch { repository.resetAllProgress() }
        _quizSession.value = QuizSessionState()
    }
}
