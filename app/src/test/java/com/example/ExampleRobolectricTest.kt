package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ads.UnityAdsManager
import com.example.ads.UnityBannerManager
import com.example.data.local.DailyActivityEntity
import com.example.data.model.DifficultyLevel
import com.example.data.model.SubjectId
import com.example.data.repository.CurriculumRepository
import com.example.data.repository.StudyRepository
import com.example.reminders.ReminderScheduler
import com.example.ui.navigation.Routes
import com.example.ui.navigation.isBannerEligibleRoute
import com.example.util.ExternalIntents
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app identity and developer branding strings match specification`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Karnataka SSLC Master 2027", context.getString(R.string.app_name))
        assertEquals("Preetam Badiger", context.getString(R.string.developer_name))
        assertEquals("@king_preetam_45", context.getString(R.string.developer_instagram_handle))
        assertEquals("https://www.instagram.com/king_preetam_45/", ExternalIntents.INSTAGRAM_PROFILE_URL)
        assertEquals("https://dsert.karnataka.gov.in/", ExternalIntents.DSERT_LBA_URL)
    }

    @Test
    fun `unity ads production configuration matches exact specification`() {
        assertFalse(UnityAdsManager.UNITY_TEST_MODE)
        assertEquals("800111836", UnityAdsManager.UNITY_GAME_ID)
        assertEquals("Rewarded_Android", UnityAdsManager.REWARDED_PLACEMENT_ID)
        assertEquals("Interstitial_Android", UnityAdsManager.INTERSTITIAL_PLACEMENT_ID)
        assertEquals("Banner_Android", UnityAdsManager.BANNER_PLACEMENT_ID)
    }

    @Test
    fun `unity content open interstitial never blocks content and prevents duplicate rapid taps`() {
        val proceedCount = AtomicInteger(0)
        // First tap when SDK/Activity is unavailable must still invoke onProceed exactly once
        UnityAdsManager.showContentOpenInterstitial(
            activity = null,
            contentKey = "test_model_paper_01"
        ) {
            proceedCount.incrementAndGet()
        }
        assertEquals(1, proceedCount.get())

        // Immediate duplicate tap on the same contentKey must be debounced (ignored)
        UnityAdsManager.showContentOpenInterstitial(
            activity = null,
            contentKey = "test_model_paper_01"
        ) {
            proceedCount.incrementAndGet()
        }
        assertEquals(1, proceedCount.get())

        // Tapping a different content item immediately must still proceed without blocking
        UnityAdsManager.showContentOpenInterstitial(
            activity = null,
            contentKey = "test_lba_math_01"
        ) {
            proceedCount.incrementAndGet()
        }
        assertEquals(2, proceedCount.get())
    }

    @Test
    fun `unity banner manager configuration, bounded retries, and eligible routes are correct`() {
        assertEquals("Banner_Android", UnityBannerManager.BANNER_PLACEMENT_ID)
        assertEquals(320, UnityBannerManager.BANNER_WIDTH_DP)
        assertEquals(50, UnityBannerManager.BANNER_HEIGHT_DP)
        assertEquals(3, UnityBannerManager.MAX_RETRY_ATTEMPTS)

        // Bounded backoff prevents infinite retry loops
        assertNotNull(UnityBannerManager.nextRetryDelayMs(0))
        assertNotNull(UnityBannerManager.nextRetryDelayMs(1))
        assertNotNull(UnityBannerManager.nextRetryDelayMs(2))
        assertNull(UnityBannerManager.nextRetryDelayMs(3))
        assertNull(UnityBannerManager.nextRetryDelayMs(-1))

        // NO_FILL detection covers both explicit NO_FILL code and Unity 4.22 NATIVE_ERROR no-fill message
        assertTrue(UnityBannerManager.isNoFillError("NO_FILL", "No fill"))
        assertTrue(
            UnityBannerManager.isNoFillError(
                "NATIVE_ERROR",
                "Unity Ads SDK ad load failed: No ad fill available for the requested placement."
            )
        )
        assertFalse(UnityBannerManager.isNoFillError("WEBVIEW_ERROR", "Timeout connecting to ad server"))

        // Banner enabled on all learning/hub screens including LBA and PYQ reading screens
        val eligibleRoutes = listOf(
            Routes.HOME,
            Routes.SUBJECTS,
            Routes.SUBJECT_DETAIL,
            Routes.CHAPTER_DETAIL,
            Routes.LBA_DETAIL,
            Routes.PRACTICE,
            Routes.PYQ,
            Routes.PYQ_DETAIL,
            Routes.MODEL_LIST,
            Routes.REVISION_HUB,
            Routes.BOOKMARKS,
            Routes.PROGRESS
        )
        eligibleRoutes.forEach { route ->
            assertTrue("Expected banner enabled on $route", isBannerEligibleRoute(route))
        }

        // Banner strictly disabled during active timed exams / MCQ answering and settings screens
        val excludedRoutes = listOf(
            Routes.MCQ_SESSION,
            Routes.MODEL_RUNNER,
            Routes.SETTINGS,
            Routes.REMINDERS,
            Routes.ABOUT_DEVELOPER,
            Routes.PRIVACY_POLICY,
            null
        )
        excludedRoutes.forEach { route ->
            assertFalse("Expected banner disabled on $route", isBannerEligibleRoute(route))
        }
    }

    @Test
    fun `all six subjects match 2026-27 KTBS chapter counts, sequential numbering, and complete LBA coverage`() {
        val repo = CurriculumRepository()
        assertEquals(6, SubjectId.entries.size)
        assertEquals("1st Lang • 01-K", SubjectId.KANNADA.boardTag)

        val expectedCounts = mapOf(
            SubjectId.MATHEMATICS to 14,
            SubjectId.SCIENCE to 13,
            SubjectId.SOCIAL_SCIENCE to 33,
            SubjectId.ENGLISH to 21,
            SubjectId.KANNADA to 18,
            SubjectId.HINDI to 21
        )

        var totalChapters = 0
        expectedCounts.forEach { (subject, expectedCount) ->
            val chapters = repo.chaptersForSubject(subject)
            assertEquals("Chapter count mismatch for $subject", expectedCount, chapters.size)
            totalChapters += chapters.size

            chapters.forEachIndexed { idx, ch ->
                assertEquals("Expected sequential chapterNumber for ${ch.id}", idx + 1, ch.chapterNumber)
                assertEquals("Subject mismatch for ${ch.id}", subject, ch.subjectId)
                assertTrue("Blank textbookEdition for ${ch.id}", ch.textbookEdition.isNotBlank())

                // Every chapter must include complete DSERT LBA material
                val lba = ch.lbaMaterial
                assertNotNull("Missing LBA material for ${ch.id}", lba)
                assertTrue("Empty LBA learningOutcomes for ${ch.id}", lba!!.learningOutcomes.isNotEmpty())
                assertTrue("Empty LBA questions for ${ch.id}", lba.questions.isNotEmpty())
                assertTrue("Blank LBA formativeActivity for ${ch.id}", lba.formativeActivity.isNotBlank())
                assertTrue("Invalid DSERT URL for ${ch.id}", lba.officialDsertUrl.startsWith("https://"))

                // Subjective questions in chapter must match chapterId and subjectId
                ch.importantQuestions.forEach { sq ->
                    assertEquals("Subjective Q ${sq.id} subject mismatch", subject, sq.subjectId)
                    assertEquals("Subjective Q ${sq.id} chapter mismatch", ch.id, sq.chapterId)
                }
            }
        }
        assertEquals(120, totalChapters)
        assertEquals(120, repo.allChapters.size)

        // Verify key rationalized Mathematics 2026-27 chapter positions
        assertEquals("Real Numbers", repo.chapterById("math_01")?.title)
        assertEquals("Polynomials", repo.chapterById("math_02")?.title)
        assertEquals("Arithmetic Progressions", repo.chapterById("math_05")?.title)
        assertEquals("Probability", repo.chapterById("math_14")?.title)
    }

    @Test
    fun `24 model question papers cover 4 individual sets per subject with valid MCQs and links`() {
        val repo = CurriculumRepository()
        assertEquals(24, repo.allModelPapers.size)

        val uniquePaperIds = repo.allModelPapers.map { it.id }.toSet()
        assertEquals(24, uniquePaperIds.size)

        SubjectId.entries.forEach { subject ->
            val subjectPapers = repo.allModelPapers.filter { it.subjectId == subject }
            assertEquals("Expected 4 model papers for $subject", 4, subjectPapers.size)
            assertEquals(listOf(1, 2, 3, 4), subjectPapers.map { it.setNumber }.sorted())

            subjectPapers.forEach { paper ->
                assertEquals(paper, repo.modelPaperById(paper.id))
                assertTrue("Invalid portal URL for ${paper.id}", paper.officialPortalUrl.startsWith("https://"))
                assertTrue("Empty descriptive items for ${paper.id}", paper.descriptiveReviewItems.isNotEmpty())
                assertTrue("Empty objective MCQs for ${paper.id}", paper.objectiveMcqIds.isNotEmpty())

                val resolvedMcqs = repo.mcqsByIds(paper.objectiveMcqIds)
                assertEquals("Some MCQ IDs missing for ${paper.id}", paper.objectiveMcqIds.size, resolvedMcqs.size)
                resolvedMcqs.forEach { mcq ->
                    assertEquals("MCQ ${mcq.id} subject mismatch in ${paper.id}", subject, mcq.subjectId)
                }
            }
        }
    }

    @Test
    fun `18 PYQ papers cover all six subjects with verified chapter links and valid solutions`() {
        val repo = CurriculumRepository()
        assertEquals(18, repo.allPyqPapers.size)

        val uniquePyqIds = repo.allPyqPapers.map { it.id }.toSet()
        assertEquals(18, uniquePyqIds.size)

        SubjectId.entries.forEach { subject ->
            val subjectPyqs = repo.allPyqPapers.filter { it.subjectId == subject }
            assertEquals("Expected 3 PYQ papers (2023-2025) for $subject", 3, subjectPyqs.size)
        }

        repo.allPyqPapers.forEach { pyq ->
            assertEquals(pyq, repo.pyqPaperById(pyq.id))
            assertTrue("Invalid PYQ year for ${pyq.id}", pyq.year in 2023..2025)
            assertTrue("Invalid portal URL for ${pyq.id}", pyq.officialPortalUrl.startsWith("https://"))
            assertTrue("Empty PYQ items for ${pyq.id}", pyq.items.isNotEmpty())
            pyq.items.forEach { item ->
                assertEquals("PYQ item ${item.id} subject mismatch", pyq.subjectId, item.subjectId)
                val chapter = repo.chapterById(item.chapterId)
                assertNotNull("PYQ item ${item.id} references unknown chapter ${item.chapterId}", chapter)
                assertEquals("PYQ item ${item.id} chapter subject mismatch", item.subjectId, chapter!!.subjectId)
                assertTrue("Blank solution for ${item.id}", item.stepByStepSolution.isNotBlank())
            }
        }
    }

    @Test
    fun `all MCQs map cleanly to verified 2026-27 chapters with zero orphaned questions`() {
        val repo = CurriculumRepository()
        assertTrue("Expected at least 120 MCQs", repo.allMcqs.size >= 120)

        val uniqueIds = repo.allMcqs.map { it.id }.toSet()
        assertEquals(repo.allMcqs.size, uniqueIds.size)

        val chapterById = repo.allChapters.associateBy { it.id }
        repo.allMcqs.forEach { q ->
            assertEquals("Expected 4 options for ${q.id}", 4, q.options.size)
            assertTrue("Invalid correctIndex for ${q.id}", q.correctIndex in 0..3)
            assertTrue("Missing explanation for ${q.id}", q.explanation.isNotBlank())
            val ch = chapterById[q.chapterId]
            assertNotNull("MCQ ${q.id} references non-existent chapterId ${q.chapterId}", ch)
            assertEquals("MCQ ${q.id} subjectId mismatches chapter ${q.chapterId}", q.subjectId, ch!!.subjectId)
        }

        SubjectId.entries.forEach { subject ->
            assertTrue("Missing MCQs for $subject", repo.mcqsForFilter(subjectId = subject).size >= 18)
        }
        DifficultyLevel.entries.forEach { diff ->
            assertTrue("Missing MCQs for difficulty $diff", repo.mcqsForFilter(difficulty = diff).isNotEmpty())
        }
    }

    @Test
    fun `study streak and reminder trigger calculations are accurate`() {
        val now = 1_760_000_000_000L
        val dayMs = 24L * 60L * 60L * 1000L
        val activities = listOf(
            DailyActivityEntity(StudyRepository.todayDateKey(now), questionsAttempted = 10),
            DailyActivityEntity(StudyRepository.todayDateKey(now - dayMs), questionsAttempted = 5),
            DailyActivityEntity(StudyRepository.todayDateKey(now - 2 * dayMs), chaptersStudied = 1)
        )
        assertEquals(3, StudyRepository.calculateStudyStreak(activities, now))

        val nextTrigger = ReminderScheduler.nextTriggerMillis(hour = 19, minute = 30, nowMillis = now)
        assertTrue(nextTrigger > now)
    }
}
