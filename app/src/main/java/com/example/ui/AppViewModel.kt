package com.example.ui

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ads.UnityAdsDiagnostics
import com.example.ads.UnityAdsManager
import com.example.data.local.BookmarkEntity
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.DailyActivityEntity
import com.example.data.local.McqAttemptEntity
import com.example.data.local.StudyReminderEntity
import com.example.data.local.TestResultEntity
import com.example.data.local.UserSettings
import com.example.data.model.ChapterContent
import com.example.data.model.DifficultyLevel
import com.example.data.model.McqQuestion
import com.example.data.model.ModelExamPaper
import com.example.data.model.SubjectId
import com.example.data.repository.CurriculumRepository
import com.example.data.repository.StudyRepository
import com.example.ui.theme.ThemePreference
import com.example.util.NetworkMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit

data class SubjectProgressSummary(
    val subjectId: SubjectId,
    val totalChapters: Int,
    val completedChapters: Int,
    val questionsAttempted: Int,
    val correctAnswers: Int
) {
    val completionFraction: Float
        get() = if (totalChapters > 0) completedChapters.toFloat() / totalChapters else 0f
    val accuracyPercent: Int
        get() = if (questionsAttempted > 0) ((correctAnswers * 100f) / questionsAttempted).toInt() else 0
}

data class WeakTopicInsight(
    val topic: String,
    val subjectId: SubjectId,
    val attempts: Int,
    val accuracyPercent: Int,
    val suggestion: String
)

data class DayActivityBar(
    val dateKey: String,
    val dayLabel: String,
    val questionsCount: Int
)

data class AppUiState(
    val settings: UserSettings = UserSettings(),
    val isOnline: Boolean = true,
    val adDiagnostics: UnityAdsDiagnostics = UnityAdsDiagnostics(),
    val daysToExam: Int = 100,
    val studyStreak: Int = 0,
    val todayQuestionsDone: Int = 0,
    val totalQuestionsAttempted: Int = 0,
    val totalCorrectAnswers: Int = 0,
    val totalIncorrectAnswers: Int = 0,
    val overallAccuracyPercent: Int = 0,
    val totalTestsCompleted: Int = 0,
    val completedChapterIds: Set<String> = emptySet(),
    val recentlyStudiedChapters: List<ChapterContent> = emptyList(),
    val subjectSummaries: List<SubjectProgressSummary> = emptyList(),
    val weeklyActivity: List<DayActivityBar> = emptyList(),
    val weakTopics: List<WeakTopicInsight> = emptyList(),
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val bookmarkedIds: Set<String> = emptySet(),
    val incorrectMcqIds: List<String> = emptyList(),
    val testHistory: List<TestResultEntity> = emptyList(),
    val reminders: List<StudyReminderEntity> = emptyList(),
    val dailyPracticeMcq: McqQuestion? = null
)

class AppViewModel(
    val curriculum: CurriculumRepository,
    private val studyRepository: StudyRepository,
    networkMonitor: NetworkMonitor
) : ViewModel() {

    private val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

    private val coreStudyDataFlow = combine(
        studyRepository.chapterProgressFlow,
        studyRepository.mcqAttemptsFlow,
        studyRepository.bookmarksFlow,
        studyRepository.testResultsFlow,
        studyRepository.dailyActivityFlow
    ) { chapters, attempts, bookmarks, tests, daily ->
        CoreStudyBundle(chapters, attempts, bookmarks, tests, daily)
    }

    val uiState: StateFlow<AppUiState> = combine(
        coreStudyDataFlow,
        studyRepository.remindersFlow,
        studyRepository.settingsFlow,
        networkMonitor.isOnline,
        UnityAdsManager.diagnostics
    ) { bundle, reminders, settings, isOnline, adDiag ->
        buildUiState(bundle, reminders, settings, isOnline, adDiag)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUiState(
            subjectSummaries = SubjectId.entries.map { subject ->
                SubjectProgressSummary(
                    subjectId = subject,
                    totalChapters = curriculum.chaptersForSubject(subject).size,
                    completedChapters = 0,
                    questionsAttempted = 0,
                    correctAnswers = 0
                )
            },
            dailyPracticeMcq = curriculum.dailyPracticeMcq(dayOfYear)
        )
    )

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    private fun buildUiState(
        bundle: CoreStudyBundle,
        reminders: List<StudyReminderEntity>,
        settings: UserSettings,
        isOnline: Boolean,
        adDiag: UnityAdsDiagnostics
    ): AppUiState {
        val now = System.currentTimeMillis()
        val diffMillis = (settings.examTargetMillis - now).coerceAtLeast(0L)
        val daysToExam = TimeUnit.MILLISECONDS.toDays(diffMillis).toInt()

        val completedIds = bundle.chapters.filter { it.isCompleted }.map { it.chapterId }.toSet()
        val recentChapters = bundle.chapters
            .sortedByDescending { it.lastStudiedAt }
            .mapNotNull { curriculum.chapterById(it.chapterId) }
            .take(5)

        val totalAttempted = bundle.attempts.sumOf { it.totalAttempts }
        val totalCorrect = bundle.attempts.sumOf { it.correctAttempts }
        val totalIncorrect = (totalAttempted - totalCorrect).coerceAtLeast(0)
        val overallAccuracy = if (totalAttempted > 0) ((totalCorrect * 100f) / totalAttempted).toInt() else 0

        val subjectSummaries = SubjectId.entries.map { subject ->
            val subjectChapters = curriculum.chaptersForSubject(subject)
            val completedCount = subjectChapters.count { completedIds.contains(it.id) }
            val subAttempts = bundle.attempts.filter { it.subjectId == subject.name }
            SubjectProgressSummary(
                subjectId = subject,
                totalChapters = subjectChapters.size,
                completedChapters = completedCount,
                questionsAttempted = subAttempts.sumOf { it.totalAttempts },
                correctAnswers = subAttempts.sumOf { it.correctAttempts }
            )
        }

        val todayKey = StudyRepository.todayDateKey(now)
        val dailyMap = bundle.daily.associateBy { it.dateKey }
        val todayDone = dailyMap[todayKey]?.questionsAttempted ?: 0
        val streak = StudyRepository.calculateStudyStreak(bundle.daily, now)
        val weeklyBars = StudyRepository.lastSevenDayKeys(now).map { (dateKey, label) ->
            DayActivityBar(
                dateKey = dateKey,
                dayLabel = label,
                questionsCount = dailyMap[dateKey]?.questionsAttempted ?: 0
            )
        }

        val weakTopics = bundle.attempts
            .groupBy { it.topic to it.subjectId }
            .mapNotNull { (key, list) ->
                val attemptsSum = list.sumOf { it.totalAttempts }
                val correctSum = list.sumOf { it.correctAttempts }
                if (attemptsSum == 0) return@mapNotNull null
                val acc = ((correctSum * 100f) / attemptsSum).toInt()
                if (acc >= 75) return@mapNotNull null
                val subject = runCatching { SubjectId.valueOf(key.second) }.getOrDefault(SubjectId.MATHEMATICS)
                WeakTopicInsight(
                    topic = key.first,
                    subjectId = subject,
                    attempts = attemptsSum,
                    accuracyPercent = acc,
                    suggestion = "Revise chapter notes & retry ${subject.shortName} MCQs on ${key.first}."
                )
            }
            .sortedBy { it.accuracyPercent }
            .take(5)

        val incorrectIds = bundle.attempts
            .filter { !it.wasLastCorrect }
            .sortedByDescending { it.lastAttemptedAt }
            .map { it.questionId }

        return AppUiState(
            settings = settings,
            isOnline = isOnline,
            adDiagnostics = adDiag,
            daysToExam = daysToExam,
            studyStreak = streak,
            todayQuestionsDone = todayDone,
            totalQuestionsAttempted = totalAttempted,
            totalCorrectAnswers = totalCorrect,
            totalIncorrectAnswers = totalIncorrect,
            overallAccuracyPercent = overallAccuracy,
            totalTestsCompleted = bundle.tests.size,
            completedChapterIds = completedIds,
            recentlyStudiedChapters = recentChapters,
            subjectSummaries = subjectSummaries,
            weeklyActivity = weeklyBars,
            weakTopics = weakTopics,
            bookmarks = bundle.bookmarks,
            bookmarkedIds = bundle.bookmarks.map { it.itemId }.toSet(),
            incorrectMcqIds = incorrectIds,
            testHistory = bundle.tests,
            reminders = reminders,
            dailyPracticeMcq = curriculum.dailyPracticeMcq(dayOfYear)
        )
    }

    fun onChapterOpened(chapter: ChapterContent) {
        viewModelScope.launch {
            studyRepository.recordChapterOpened(chapter.id, chapter.subjectId)
        }
    }

    fun toggleChapterCompleted(chapter: ChapterContent) {
        viewModelScope.launch {
            studyRepository.toggleChapterCompleted(chapter.id, chapter.subjectId)
        }
    }

    fun recordMcqAnswer(question: McqQuestion, selectedIndex: Int) {
        viewModelScope.launch {
            studyRepository.recordMcqAnswer(question, selectedIndex)
        }
    }

    fun toggleMcqBookmark(question: McqQuestion) {
        viewModelScope.launch {
            val saved = studyRepository.toggleBookmark(
                itemId = question.id,
                itemType = "MCQ",
                subjectId = question.subjectId,
                title = question.question,
                subtitle = "${question.subjectId.displayName} • ${question.topic} (${question.difficulty.label})",
                answerPreview = "Correct: ${question.options.getOrElse(question.correctIndex) { "" }} — ${question.explanation}"
            )
            _toastMessage.value = if (saved) "Question bookmarked for revision" else "Removed from bookmarks"
        }
    }

    fun toggleGenericBookmark(
        itemId: String,
        itemType: String,
        subjectId: SubjectId,
        title: String,
        subtitle: String,
        answerPreview: String
    ) {
        viewModelScope.launch {
            val saved = studyRepository.toggleBookmark(
                itemId = itemId,
                itemType = itemType,
                subjectId = subjectId,
                title = title,
                subtitle = subtitle,
                answerPreview = answerPreview
            )
            _toastMessage.value = if (saved) "Saved to Bookmarks" else "Removed from Bookmarks"
        }
    }

    fun removeBookmark(itemId: String) {
        viewModelScope.launch {
            studyRepository.removeBookmark(itemId)
        }
    }

    fun recordPracticeOrExamResult(
        testType: String,
        subjectId: String,
        title: String,
        totalQuestions: Int,
        correctCount: Int,
        incorrectCount: Int,
        marksObtained: Int,
        maxMarks: Int,
        durationSeconds: Int
    ) {
        viewModelScope.launch {
            studyRepository.saveTestResult(
                testType = testType,
                subjectId = subjectId,
                title = title,
                totalQuestions = totalQuestions,
                correctCount = correctCount,
                incorrectCount = incorrectCount,
                marksObtained = marksObtained,
                maxMarks = maxMarks,
                durationSeconds = durationSeconds
            )
        }
    }

    fun addReminder(
        title: String,
        subjectId: SubjectId?,
        reminderType: String,
        hour: Int,
        minute: Int,
        message: String
    ) {
        viewModelScope.launch {
            studyRepository.addReminder(title, subjectId, reminderType, hour, minute, message)
            _toastMessage.value = "Study reminder scheduled"
        }
    }

    fun toggleReminder(reminder: StudyReminderEntity, enabled: Boolean) {
        viewModelScope.launch {
            studyRepository.toggleReminder(reminder, enabled)
        }
    }

    fun deleteReminder(reminderId: Int) {
        viewModelScope.launch {
            studyRepository.deleteReminder(reminderId)
            _toastMessage.value = "Reminder deleted"
        }
    }

    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch { studyRepository.setThemePreference(preference) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { studyRepository.setNotificationsEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { studyRepository.setSoundEnabled(enabled) }
    }

    fun setDailyTarget(target: Int) {
        viewModelScope.launch { studyRepository.setDailyTarget(target) }
    }

    fun setPrivacyConsent(activity: Activity?, granted: Boolean) {
        viewModelScope.launch {
            studyRepository.setPrivacyConsent(granted)
            activity?.let { UnityAdsManager.applyStudentPrivacyMetadata(it, granted) }
            _toastMessage.value = if (granted) "Student privacy preferences updated" else "Non-behavioral minimal ad settings saved"
        }
    }

    fun requestOptionalRewardedAd(activity: Activity?) {
        UnityAdsManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    studyRepository.grantRewardedBonus()
                    _toastMessage.value = "Thank you! Bonus Exam Strategy Pack & +1 Scholar Star unlocked."
                }
            },
            onUnavailableOrDismissed = { reason ->
                _toastMessage.value = reason
            }
        )
    }

    fun showPostExamInterstitialIfEligible(activity: Activity?) {
        UnityAdsManager.showInterstitialIfEligible(activity)
    }

    fun openContentWithInterstitial(
        activity: Activity?,
        contentKey: String,
        onProceed: () -> Unit
    ) {
        UnityAdsManager.showContentOpenInterstitial(
            activity = activity,
            contentKey = contentKey,
            onProceed = onProceed
        )
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            studyRepository.resetAllProgress()
            _toastMessage.value = "All study progress and bookmarks have been reset."
        }
    }

    fun buildMcqSession(
        subjectId: SubjectId?,
        chapterId: String?,
        topic: String?,
        difficulty: DifficultyLevel?,
        randomMode: Boolean,
        onlyBookmarked: Boolean,
        onlyIncorrect: Boolean
    ): List<McqQuestion> {
        val state = uiState.value
        val base = when {
            onlyBookmarked -> curriculum.mcqsByIds(
                state.bookmarks.filter { it.itemType == "MCQ" }.map { it.itemId }
            )
            onlyIncorrect -> curriculum.mcqsByIds(state.incorrectMcqIds)
            else -> curriculum.mcqsForFilter(subjectId, chapterId, topic, difficulty)
        }
        val deduplicated = base.distinctBy { it.id }
        return if (randomMode) deduplicated.shuffled().take(15) else deduplicated
    }

    fun modelPaperQuestions(paper: ModelExamPaper): List<McqQuestion> =
        curriculum.mcqsByIds(paper.objectiveMcqIds)

    private data class CoreStudyBundle(
        val chapters: List<ChapterProgressEntity>,
        val attempts: List<McqAttemptEntity>,
        val bookmarks: List<BookmarkEntity>,
        val tests: List<TestResultEntity>,
        val daily: List<DailyActivityEntity>
    )

    companion object {
        fun factory(
            curriculum: CurriculumRepository,
            studyRepository: StudyRepository,
            networkMonitor: NetworkMonitor
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AppViewModel(curriculum, studyRepository, networkMonitor) as T
            }
        }
    }
}
