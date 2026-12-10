package com.example

import com.example.ads.UnityAdsManager
import com.example.data.cloud.CloudPyqPaper
import com.example.data.cloud.GoogleAuthManager
import com.example.data.cloud.PdfFileUploader
import com.example.data.cloud.PublicationStatus
import com.example.data.cloud.safeSubjectId
import com.example.data.model.SubjectId
import com.example.data.repository.CurriculumRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminCloudLogicTest {

    @Test
    fun `super administrator identity matches specification`() {
        assertEquals("Preetam Badiger", GoogleAuthManager.SUPER_ADMIN_NAME)
        assertEquals("Super Administrator", GoogleAuthManager.SUPER_ADMIN_ROLE)
        assertEquals("preetambadiger265@gmail.com", GoogleAuthManager.SUPER_ADMIN_EMAIL)
        assertFalse(GoogleAuthManager.isSuperAdminUser(null))
    }

    @Test
    fun `publication status parses cleanly and defaults unknown values to DRAFT`() {
        assertEquals(PublicationStatus.DRAFT, PublicationStatus.fromRaw("DRAFT"))
        assertEquals(PublicationStatus.PUBLISHED, PublicationStatus.fromRaw("PUBLISHED"))
        assertEquals(PublicationStatus.ARCHIVED, PublicationStatus.fromRaw("ARCHIVED"))
        assertEquals(PublicationStatus.DRAFT, PublicationStatus.fromRaw(null))
        assertEquals(PublicationStatus.DRAFT, PublicationStatus.fromRaw("UNKNOWN_STATE"))
    }

    @Test
    fun `safeSubjectId resolves all six SSLC subjects and handles invalid values safely`() {
        SubjectId.entries.forEach { subject ->
            assertEquals(subject, safeSubjectId(subject.name))
        }
        assertEquals(SubjectId.MATHEMATICS, safeSubjectId(null))
        assertEquals(SubjectId.MATHEMATICS, safeSubjectId("INVALID_SUBJECT"))
    }

    @Test
    fun `pdf uploader url validator enforces strict https only and size formatting is accurate`() {
        assertEquals(25L * 1024L * 1024L, PdfFileUploader.MAX_PDF_BYTES)

        assertTrue(PdfFileUploader.isValidOptionalHttpsUrl(""))
        assertTrue(PdfFileUploader.isValidOptionalHttpsUrl("   "))
        assertTrue(PdfFileUploader.isValidOptionalHttpsUrl("https://firebasestorage.googleapis.com/v0/b/test/o/paper.pdf"))
        assertFalse(PdfFileUploader.isValidOptionalHttpsUrl("http://insecure.example.com/paper.pdf"))
        assertFalse(PdfFileUploader.isValidOptionalHttpsUrl("javascript:alert(1)"))
        assertFalse(PdfFileUploader.isValidOptionalHttpsUrl("file:///etc/passwd"))
        assertFalse(PdfFileUploader.isValidOptionalHttpsUrl("https://example.com/" + "a".repeat(1020)))

        assertEquals("0 KB", PdfFileUploader.formatFileSize(0L))
        assertEquals("0 KB", PdfFileUploader.formatFileSize(-10L))
        assertEquals("512.0 KB", PdfFileUploader.formatFileSize(512L * 1024L))
        assertEquals("2.50 MB", PdfFileUploader.formatFileSize((2.5 * 1024 * 1024).toLong()))
    }

    @Test
    fun `pyq allowed mediums and student curriculum remain completely intact`() {
        assertEquals(listOf("English", "Kannada", "Hindi", "Bilingual"), CloudPyqPaper.ALLOWED_MEDIUMS)

        val repo = CurriculumRepository()
        assertEquals(6, SubjectId.entries.size)
        assertEquals(120, repo.allChapters.size)
        assertEquals(24, repo.allModelPapers.size)
        assertEquals(18, repo.allPyqPapers.size)

        // Ensure existing Student Version Unity Ads configuration is preserved untouched
        assertFalse(UnityAdsManager.UNITY_TEST_MODE)
        assertEquals("800111836", UnityAdsManager.UNITY_GAME_ID)
    }
}
