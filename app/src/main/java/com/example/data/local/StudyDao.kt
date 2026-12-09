package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    // Chapter Progress
    @Query("SELECT * FROM chapter_progress ORDER BY lastStudiedAt DESC")
    fun observeAllChapterProgress(): Flow<List<ChapterProgressEntity>>

    @Query("SELECT * FROM chapter_progress WHERE chapterId = :chapterId LIMIT 1")
    suspend fun getChapterProgress(chapterId: String): ChapterProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChapterProgress(entity: ChapterProgressEntity)

    // MCQ Attempts
    @Query("SELECT * FROM mcq_attempts ORDER BY lastAttemptedAt DESC")
    fun observeAllMcqAttempts(): Flow<List<McqAttemptEntity>>

    @Query("SELECT * FROM mcq_attempts WHERE questionId = :questionId LIMIT 1")
    suspend fun getMcqAttempt(questionId: String): McqAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMcqAttempt(entity: McqAttemptEntity)

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY savedAt DESC")
    fun observeAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE itemId = :itemId)")
    suspend fun isBookmarked(itemId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(entity: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE itemId = :itemId")
    suspend fun deleteBookmark(itemId: String)

    // Test Results
    @Query("SELECT * FROM test_results ORDER BY completedAt DESC")
    fun observeAllTestResults(): Flow<List<TestResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestResult(entity: TestResultEntity): Long

    // Daily Activity
    @Query("SELECT * FROM daily_activity ORDER BY dateKey DESC LIMIT 14")
    fun observeRecentDailyActivity(): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyActivity(dateKey: String): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(entity: DailyActivityEntity)

    // Study Reminders
    @Query("SELECT * FROM study_reminders ORDER BY hour ASC, minute ASC")
    fun observeAllReminders(): Flow<List<StudyReminderEntity>>

    @Query("SELECT * FROM study_reminders WHERE isEnabled = 1")
    suspend fun getEnabledRemindersOnce(): List<StudyReminderEntity>

    @Query("SELECT COUNT(*) FROM study_reminders")
    suspend fun getReminderCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(entity: StudyReminderEntity): Long

    @Update
    suspend fun updateReminder(entity: StudyReminderEntity)

    @Query("DELETE FROM study_reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Int)

    // Reset all progress
    @Query("DELETE FROM chapter_progress")
    suspend fun clearChapterProgress()

    @Query("DELETE FROM mcq_attempts")
    suspend fun clearMcqAttempts()

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    @Query("DELETE FROM test_results")
    suspend fun clearTestResults()

    @Query("DELETE FROM daily_activity")
    suspend fun clearDailyActivity()
}
