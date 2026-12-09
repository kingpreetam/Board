package com.example.data.repository

import android.content.Context
import com.example.data.local.BookmarkEntity
import com.example.data.local.ChapterProgressEntity
import com.example.data.local.DailyActivityEntity
import com.example.data.local.McqAttemptEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.StudyDao
import com.example.data.local.StudyReminderEntity
import com.example.data.local.TestResultEntity
import com.example.data.local.UserSettings
import com.example.data.model.McqQuestion
import com.example.data.model.SubjectId
import com.example.reminders.ReminderScheduler
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class StudyRepository(
    private val context: Context,
    private val studyDao: StudyDao,
    private val preferencesRepository: PreferencesRepository
) {
    val chapterProgressFlow: Flow<List<ChapterProgressEntity>> = studyDao.observeAllChapterProgress()
    val mcqAttemptsFlow: Flow<List<McqAttemptEntity>> = studyDao.observeAllMcqAttempts()
    val bookmarksFlow: Flow<List<BookmarkEntity>> = studyDao.observeAllBookmarks()
    val testResultsFlow: Flow<List<TestResultEntity>> = studyDao.observeAllTestResults()
    val dailyActivityFlow: Flow<List<DailyActivityEntity>> = studyDao.observeRecentDailyActivity()
    val remindersFlow: Flow<List<StudyReminderEntity>> = studyDao.observeAllReminders()
    val settingsFlow: Flow<UserSettings> = preferencesRepository.settingsFlow

    suspend fun initializeRemindersIfNeeded() {
        ReminderScheduler.ensureNotificationChannel(context)
        if (studyDao.getReminderCount() == 0) {
            val defaults = listOf(
                StudyReminderEntity(
                    title = "Daily SSLC Study Session",
                    subjectId = null,
                    reminderType = "DAILY",
                    hour = 19,
                    minute = 0,
                    isEnabled = true,
                    message = "Complete your daily SSLC 2027 goal and practice 15 MCQs!"
                ),
                StudyReminderEntity(
                    title = "Morning Revision Capsule",
                    subjectId = SubjectId.MATHEMATICS.name,
                    reminderType = "REVISION",
                    hour = 6,
                    minute = 30,
                    isEnabled = false,
                    message = "Revise Mathematics formulas & Science key definitions for 15 minutes."
                )
            )
            defaults.forEach { studyDao.insertReminder(it) }
        }
        ReminderScheduler.rescheduleAllEnabled(context)
    }

    suspend fun recordChapterOpened(chapterId: String, subjectId: SubjectId) {
        val existing = studyDao.getChapterProgress(chapterId)
        val updated = existing?.copy(lastStudiedAt = System.currentTimeMillis())
            ?: ChapterProgressEntity(
                chapterId = chapterId,
                subjectId = subjectId.name,
                isCompleted = false,
                isSavedOffline = true,
                lastStudiedAt = System.currentTimeMillis()
            )
        studyDao.upsertChapterProgress(updated)
        incrementDailyActivity(chaptersDelta = if (existing == null) 1 else 0)
    }

    suspend fun toggleChapterCompleted(chapterId: String, subjectId: SubjectId) {
        val existing = studyDao.getChapterProgress(chapterId)
        val newCompleted = !(existing?.isCompleted ?: false)
        studyDao.upsertChapterProgress(
            ChapterProgressEntity(
                chapterId = chapterId,
                subjectId = subjectId.name,
                isCompleted = newCompleted,
                isSavedOffline = true,
                lastStudiedAt = System.currentTimeMillis()
            )
        )
        if (newCompleted) {
            incrementDailyActivity(chaptersDelta = 1)
        }
    }

    suspend fun recordMcqAnswer(question: McqQuestion, selectedIndex: Int) {
        val isCorrect = selectedIndex == question.correctIndex
        val existing = studyDao.getMcqAttempt(question.id)
        studyDao.upsertMcqAttempt(
            McqAttemptEntity(
                questionId = question.id,
                subjectId = question.subjectId.name,
                chapterId = question.chapterId,
                topic = question.topic,
                totalAttempts = (existing?.totalAttempts ?: 0) + 1,
                correctAttempts = (existing?.correctAttempts ?: 0) + if (isCorrect) 1 else 0,
                lastSelectedIndex = selectedIndex,
                wasLastCorrect = isCorrect,
                lastAttemptedAt = System.currentTimeMillis()
            )
        )
        incrementDailyActivity(
            questionsDelta = 1,
            correctDelta = if (isCorrect) 1 else 0
        )
    }

    suspend fun toggleBookmark(
        itemId: String,
        itemType: String,
        subjectId: SubjectId,
        title: String,
        subtitle: String,
        answerPreview: String
    ): Boolean {
        return if (studyDao.isBookmarked(itemId)) {
            studyDao.deleteBookmark(itemId)
            false
        } else {
            studyDao.insertBookmark(
                BookmarkEntity(
                    itemId = itemId,
                    itemType = itemType,
                    subjectId = subjectId.name,
                    title = title,
                    subtitle = subtitle,
                    answerPreview = answerPreview,
                    savedAt = System.currentTimeMillis()
                )
            )
            true
        }
    }

    suspend fun removeBookmark(itemId: String) {
        studyDao.deleteBookmark(itemId)
    }

    suspend fun saveTestResult(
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
        val pct = if (maxMarks > 0) (marksObtained.toFloat() / maxMarks.toFloat()) * 100f else 0f
        studyDao.insertTestResult(
            TestResultEntity(
                testType = testType,
                subjectId = subjectId,
                title = title,
                totalQuestions = totalQuestions,
                correctCount = correctCount,
                incorrectCount = incorrectCount,
                marksObtained = marksObtained,
                maxMarks = maxMarks,
                percentage = pct,
                durationSeconds = durationSeconds,
                completedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun addReminder(
        title: String,
        subjectId: SubjectId?,
        reminderType: String,
        hour: Int,
        minute: Int,
        message: String
    ) {
        val entity = StudyReminderEntity(
            title = title,
            subjectId = subjectId?.name,
            reminderType = reminderType,
            hour = hour,
            minute = minute,
            isEnabled = true,
            message = message
        )
        val generatedId = studyDao.insertReminder(entity).toInt()
        ReminderScheduler.scheduleReminder(context, entity.copy(id = generatedId))
    }

    suspend fun toggleReminder(reminder: StudyReminderEntity, enabled: Boolean) {
        val updated = reminder.copy(isEnabled = enabled)
        studyDao.updateReminder(updated)
        if (enabled) {
            ReminderScheduler.scheduleReminder(context, updated)
        } else {
            ReminderScheduler.cancelReminder(context, updated.id)
        }
    }

    suspend fun deleteReminder(reminderId: Int) {
        ReminderScheduler.cancelReminder(context, reminderId)
        studyDao.deleteReminderById(reminderId)
    }

    suspend fun setThemePreference(preference: ThemePreference) =
        preferencesRepository.setThemePreference(preference)

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        preferencesRepository.setNotificationsEnabled(enabled)
        if (enabled) {
            ReminderScheduler.rescheduleAllEnabled(context)
        } else {
            studyDao.getEnabledRemindersOnce().forEach {
                ReminderScheduler.cancelReminder(context, it.id)
            }
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) = preferencesRepository.setSoundEnabled(enabled)
    suspend fun setDailyTarget(target: Int) = preferencesRepository.setDailyQuestionTarget(target)
    suspend fun setPrivacyConsent(granted: Boolean) = preferencesRepository.setPrivacyConsentGranted(granted)
    suspend fun grantRewardedBonus() = preferencesRepository.grantRewardedBonus()

    suspend fun resetAllProgress() {
        studyDao.clearChapterProgress()
        studyDao.clearMcqAttempts()
        studyDao.clearBookmarks()
        studyDao.clearTestResults()
        studyDao.clearDailyActivity()
        preferencesRepository.resetRewardStats()
    }

    private suspend fun incrementDailyActivity(
        questionsDelta: Int = 0,
        correctDelta: Int = 0,
        chaptersDelta: Int = 0
    ) {
        val key = todayDateKey()
        val existing = studyDao.getDailyActivity(key)
        studyDao.upsertDailyActivity(
            DailyActivityEntity(
                dateKey = key,
                questionsAttempted = (existing?.questionsAttempted ?: 0) + questionsDelta,
                correctAnswers = (existing?.correctAnswers ?: 0) + correctDelta,
                chaptersStudied = (existing?.chaptersStudied ?: 0) + chaptersDelta
            )
        )
    }

    companion object {
        fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return sdf.format(Date(nowMillis))
        }

        fun calculateStudyStreak(activities: List<DailyActivityEntity>, nowMillis: Long = System.currentTimeMillis()): Int {
            val activeDays = activities
                .filter { it.questionsAttempted > 0 || it.chaptersStudied > 0 }
                .map { it.dateKey }
                .toSet()
            if (activeDays.isEmpty()) return 0

            val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)

            var streak = 0
            // Allow streak to start today or yesterday if student hasn't studied yet today
            if (!activeDays.contains(sdf.format(cal.time))) {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                if (!activeDays.contains(sdf.format(cal.time))) return 0
            }

            while (activeDays.contains(sdf.format(cal.time))) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
            return streak
        }

        fun lastSevenDayKeys(nowMillis: Long = System.currentTimeMillis()): List<Pair<String, String>> {
            val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val labelFmt = SimpleDateFormat("EEE", Locale.US)
            val result = mutableListOf<Pair<String, String>>()
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -6)
            }
            repeat(7) {
                result.add(keyFmt.format(cal.time) to labelFmt.format(cal.time))
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            return result
        }
    }
}
