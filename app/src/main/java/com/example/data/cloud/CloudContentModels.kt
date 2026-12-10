package com.example.data.cloud

import androidx.annotation.Keep
import com.example.data.model.SubjectId
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties

enum class PublicationStatus(val label: String) {
    DRAFT("Draft"),
    PUBLISHED("Published"),
    ARCHIVED("Archived");

    companion object {
        fun fromRaw(raw: String?): PublicationStatus =
            entries.firstOrNull { it.name == raw } ?: DRAFT
    }
}

fun safeSubjectId(raw: String?): SubjectId =
    SubjectId.entries.firstOrNull { it.name == raw } ?: SubjectId.MATHEMATICS

@Keep
@IgnoreExtraProperties
data class CloudModelPaper(
    @DocumentId val documentId: String = "",
    val paperNumber: Int = 1,
    val subject: SubjectId = SubjectId.MATHEMATICS,
    val title: String = "",
    val academicYear: String = "2026-2027",
    val pdfUrl: String = "",
    val answerKeyUrl: String = "",
    val description: String = "",
    val fileName: String = "",
    val fileSizeBytes: Long = 0L,
    val storagePath: String = "",
    val publicationStatus: PublicationStatus = PublicationStatus.DRAFT,
    val uploadedByUid: String = "",
    val uploadDate: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): CloudModelPaper = CloudModelPaper(
            documentId = doc.id,
            paperNumber = (doc.getLong("paper_number") ?: 1L).toInt().coerceIn(1, 24),
            subject = safeSubjectId(doc.getString("subject")),
            title = doc.getString("title").orEmpty(),
            academicYear = doc.getString("academic_year") ?: "2026-2027",
            pdfUrl = doc.getString("pdf_url").orEmpty(),
            answerKeyUrl = doc.getString("answer_key_url").orEmpty(),
            description = doc.getString("description").orEmpty(),
            fileName = doc.getString("file_name").orEmpty(),
            fileSizeBytes = doc.getLong("file_size_bytes") ?: 0L,
            storagePath = doc.getString("storage_path").orEmpty(),
            publicationStatus = PublicationStatus.fromRaw(doc.getString("publication_status")),
            uploadedByUid = doc.getString("uploaded_by_uid").orEmpty(),
            uploadDate = doc.getTimestamp("upload_date", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = doc.getTimestamp("updated_at", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }
}

@Keep
@IgnoreExtraProperties
data class CloudLbaMaterial(
    @DocumentId val documentId: String = "",
    val subject: SubjectId = SubjectId.MATHEMATICS,
    val chapterId: String = "",
    val chapterNumber: Int = 1,
    val chapterName: String = "",
    val title: String = "",
    val pdfUrl: String = "",
    val questionsText: String = "",
    val answersText: String = "",
    val mcqsText: String = "",
    val explanationsText: String = "",
    val fileName: String = "",
    val fileSizeBytes: Long = 0L,
    val storagePath: String = "",
    val publicationStatus: PublicationStatus = PublicationStatus.DRAFT,
    val uploadedByUid: String = "",
    val uploadDate: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): CloudLbaMaterial = CloudLbaMaterial(
            documentId = doc.id,
            subject = safeSubjectId(doc.getString("subject")),
            chapterId = doc.getString("chapter_id").orEmpty(),
            chapterNumber = (doc.getLong("chapter_number") ?: 1L).toInt().coerceIn(1, 50),
            chapterName = doc.getString("chapter_name").orEmpty(),
            title = doc.getString("title").orEmpty(),
            pdfUrl = doc.getString("pdf_url").orEmpty(),
            questionsText = doc.getString("questions_text").orEmpty(),
            answersText = doc.getString("answers_text").orEmpty(),
            mcqsText = doc.getString("mcqs_text").orEmpty(),
            explanationsText = doc.getString("explanations_text").orEmpty(),
            fileName = doc.getString("file_name").orEmpty(),
            fileSizeBytes = doc.getLong("file_size_bytes") ?: 0L,
            storagePath = doc.getString("storage_path").orEmpty(),
            publicationStatus = PublicationStatus.fromRaw(doc.getString("publication_status")),
            uploadedByUid = doc.getString("uploaded_by_uid").orEmpty(),
            uploadDate = doc.getTimestamp("upload_date", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = doc.getTimestamp("updated_at", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }
}

@Keep
@IgnoreExtraProperties
data class CloudPyqPaper(
    @DocumentId val documentId: String = "",
    val subject: SubjectId = SubjectId.MATHEMATICS,
    val examinationYear: Int = 2025,
    val medium: String = "English",
    val title: String = "",
    val pdfUrl: String = "",
    val answerKeyUrl: String = "",
    val solutionsText: String = "",
    val fileName: String = "",
    val fileSizeBytes: Long = 0L,
    val storagePath: String = "",
    val publicationStatus: PublicationStatus = PublicationStatus.DRAFT,
    val uploadedByUid: String = "",
    val uploadDate: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    companion object {
        val ALLOWED_MEDIUMS = listOf("English", "Kannada", "Hindi", "Bilingual")

        fun fromSnapshot(doc: DocumentSnapshot): CloudPyqPaper = CloudPyqPaper(
            documentId = doc.id,
            subject = safeSubjectId(doc.getString("subject")),
            examinationYear = (doc.getLong("examination_year") ?: 2025L).toInt().coerceIn(2015, 2035),
            medium = doc.getString("medium")?.takeIf { it in ALLOWED_MEDIUMS } ?: "English",
            title = doc.getString("title").orEmpty(),
            pdfUrl = doc.getString("pdf_url").orEmpty(),
            answerKeyUrl = doc.getString("answer_key_url").orEmpty(),
            solutionsText = doc.getString("solutions_text").orEmpty(),
            fileName = doc.getString("file_name").orEmpty(),
            fileSizeBytes = doc.getLong("file_size_bytes") ?: 0L,
            storagePath = doc.getString("storage_path").orEmpty(),
            publicationStatus = PublicationStatus.fromRaw(doc.getString("publication_status")),
            uploadedByUid = doc.getString("uploaded_by_uid").orEmpty(),
            uploadDate = doc.getTimestamp("upload_date", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = doc.getTimestamp("updated_at", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }
}

@Keep
@IgnoreExtraProperties
data class CloudChapterRecord(
    @DocumentId val documentId: String = "",
    val subject: SubjectId = SubjectId.MATHEMATICS,
    val chapterNumber: Int = 1,
    val unitGroup: String = "Textbook Unit",
    val title: String = "",
    val chapterNotes: String = "",
    val assignedMcqs: String = "",
    val assignedLba: String = "",
    val assignedPyqs: String = "",
    val notesPdfUrl: String = "",
    val fileName: String = "",
    val fileSizeBytes: Long = 0L,
    val storagePath: String = "",
    val publicationStatus: PublicationStatus = PublicationStatus.PUBLISHED,
    val uploadedByUid: String = "",
    val uploadDate: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): CloudChapterRecord = CloudChapterRecord(
            documentId = doc.id,
            subject = safeSubjectId(doc.getString("subject")),
            chapterNumber = (doc.getLong("chapter_number") ?: 1L).toInt().coerceIn(1, 50),
            unitGroup = doc.getString("unit_group") ?: "Textbook Unit",
            title = doc.getString("title").orEmpty(),
            chapterNotes = doc.getString("chapter_notes").orEmpty(),
            assignedMcqs = doc.getString("assigned_mcqs").orEmpty(),
            assignedLba = doc.getString("assigned_lba").orEmpty(),
            assignedPyqs = doc.getString("assigned_pyqs").orEmpty(),
            notesPdfUrl = doc.getString("notes_pdf_url").orEmpty(),
            fileName = doc.getString("file_name").orEmpty(),
            fileSizeBytes = doc.getLong("file_size_bytes") ?: 0L,
            storagePath = doc.getString("storage_path").orEmpty(),
            publicationStatus = PublicationStatus.fromRaw(doc.getString("publication_status")),
            uploadedByUid = doc.getString("uploaded_by_uid").orEmpty(),
            uploadDate = doc.getTimestamp("upload_date", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = doc.getTimestamp("updated_at", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }
}

@Keep
@IgnoreExtraProperties
data class UploadAuditLog(
    @DocumentId val logId: String = "",
    val action: String = "UPDATE",
    val collectionName: String = "model_papers",
    val targetDocId: String = "",
    val adminUid: String = "",
    val adminEmail: String = "",
    val status: String = "SUCCESS",
    val details: String = "",
    val createdAt: Timestamp? = null
) {
    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): UploadAuditLog = UploadAuditLog(
            logId = doc.id,
            action = doc.getString("action") ?: "UPDATE",
            collectionName = doc.getString("collection_name") ?: "model_papers",
            targetDocId = doc.getString("target_doc_id").orEmpty(),
            adminUid = doc.getString("admin_uid").orEmpty(),
            adminEmail = doc.getString("admin_email").orEmpty(),
            status = doc.getString("status") ?: "SUCCESS",
            details = doc.getString("details").orEmpty(),
            createdAt = doc.getTimestamp("created_at", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }
}

data class ValidatedPdfMeta(
    val uriString: String,
    val fileName: String,
    val fileSizeBytes: Long
)

data class UploadedPdfResult(
    val downloadUrl: String,
    val fileName: String,
    val fileSizeBytes: Long,
    val storagePath: String
)

data class StudentCloudBundle(
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val isAdminAccount: Boolean = false,
    val isSyncing: Boolean = false,
    val syncError: String? = null,
    val publishedModelPapers: List<CloudModelPaper> = emptyList(),
    val publishedLbaMaterials: List<CloudLbaMaterial> = emptyList(),
    val publishedPyqPapers: List<CloudPyqPaper> = emptyList(),
    val publishedChapters: List<CloudChapterRecord> = emptyList()
)
