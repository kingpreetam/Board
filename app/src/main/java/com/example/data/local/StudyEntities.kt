package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chapter_progress")
data class ChapterProgressEntity(
    @PrimaryKey val chapterId: String,
    val subjectId: String,
    val isCompleted: Boolean = false,
    val isSavedOffline: Boolean = true,
    val lastStudiedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mcq_attempts")
data class McqAttemptEntity(
    @PrimaryKey val questionId: String,
    val subjectId: String,
    val chapterId: String,
    val topic: String,
    val totalAttempts: Int = 0,
    val correctAttempts: Int = 0,
    val lastSelectedIndex: Int = -1,
    val wasLastCorrect: Boolean = false,
    val lastAttemptedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val itemId: String,
    val itemType: String, // "MCQ", "SUBJECTIVE", "PYQ", "CHAPTER"
    val subjectId: String,
    val title: String,
    val subtitle: String,
    val answerPreview: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "test_results")
data class TestResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val testType: String, // "MCQ_PRACTICE", "MODEL_EXAM"
    val subjectId: String,
    val title: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val marksObtained: Int,
    val maxMarks: Int,
    val percentage: Float,
    val durationSeconds: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val dateKey: String, // YYYY-MM-DD
    val questionsAttempted: Int = 0,
    val correctAnswers: Int = 0,
    val chaptersStudied: Int = 0
)

@Entity(tableName = "study_reminders")
data class StudyReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subjectId: String?, // null means All Subjects / General
    val reminderType: String, // "DAILY", "SUBJECT", "REVISION"
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = true,
    val message: String
)
