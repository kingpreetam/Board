package com.example.data.cloud

import android.content.Context
import com.example.R
import com.example.data.model.SubjectId
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CloudContentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    // Resolves the provisioned named enterprise Firestore database ID strictly from XML resources
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val COL_MODEL_PAPERS = "model_papers"
        const val COL_LBA_MATERIALS = "lba_materials"
        const val COL_PYQ_PAPERS = "pyq_papers"
        const val COL_CHAPTERS = "chapters"
        const val COL_AUDIT_LOGS = "upload_audit_logs"
        private val DOC_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]{1,128}$")
    }

    private fun requireSignedInUser(): Pair<String, String> {
        val user = auth.currentUser
            ?: throw IllegalStateException("Please sign in with Google before accessing cloud content.")
        return user.uid to (user.email ?: "unknown@admin")
    }

    private fun sanitizeDocId(raw: String, prefix: String): String {
        val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        return if (cleaned.isNotBlank() && DOC_ID_REGEX.matches(cleaned)) {
            cleaned
        } else {
            "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        }
    }

    // =========================================================================
    // STUDENT REAL-TIME OBSERVERS (Strictly PUBLISHED filter matching rules)
    // =========================================================================

    fun observePublishedModelPapers(): Flow<List<CloudModelPaper>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection(COL_MODEL_PAPERS)
                .whereEqualTo("publication_status", PublicationStatus.PUBLISHED.name)
                .snapshots()
                .map { snap ->
                    snap.documents.map { CloudModelPaper.fromSnapshot(it) }
                        .sortedBy { it.paperNumber }
                }
                .catch { error ->
                    logStreamErrorIfStillSignedIn(error, uid, COL_MODEL_PAPERS)
                    throw error
                }
        )
    }

    fun observePublishedLbaMaterials(): Flow<List<CloudLbaMaterial>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection(COL_LBA_MATERIALS)
                .whereEqualTo("publication_status", PublicationStatus.PUBLISHED.name)
                .snapshots()
                .map { snap ->
                    snap.documents.map { CloudLbaMaterial.fromSnapshot(it) }
                        .sortedWith(compareBy({ it.subject.ordinal }, { it.chapterNumber }))
                }
                .catch { error ->
                    logStreamErrorIfStillSignedIn(error, uid, COL_LBA_MATERIALS)
                    throw error
                }
        )
    }

    fun observePublishedPyqPapers(): Flow<List<CloudPyqPaper>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection(COL_PYQ_PAPERS)
                .whereEqualTo("publication_status", PublicationStatus.PUBLISHED.name)
                .snapshots()
                .map { snap ->
                    snap.documents.map { CloudPyqPaper.fromSnapshot(it) }
                        .sortedWith(compareByDescending<CloudPyqPaper> { it.examinationYear }.thenBy { it.subject.ordinal })
                }
                .catch { error ->
                    logStreamErrorIfStillSignedIn(error, uid, COL_PYQ_PAPERS)
                    throw error
                }
        )
    }

    fun observePublishedChapters(): Flow<List<CloudChapterRecord>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection(COL_CHAPTERS)
                .whereEqualTo("publication_status", PublicationStatus.PUBLISHED.name)
                .snapshots()
                .map { snap ->
                    snap.documents.map { CloudChapterRecord.fromSnapshot(it) }
                        .sortedWith(compareBy({ it.subject.ordinal }, { it.chapterNumber }))
                }
                .catch { error ->
                    logStreamErrorIfStillSignedIn(error, uid, COL_CHAPTERS)
                    throw error
                }
        )
    }

    // =========================================================================
    // ADMIN REAL-TIME OBSERVERS (All statuses — Super Admin verified by rules)
    // =========================================================================

    fun observeAllModelPapers(): Flow<List<CloudModelPaper>> = flow {
        val uid = requireSignedInUser().first
        emitAll(
            db.collection(COL_MODEL_PAPERS)
                .snapshots()
                .map { snap ->
                    snap.documents.map { CloudModelPaper.fromSnapshot(it) }
                        .sortedBy { it.paperNumber }
                }
                .catch { error ->
                    logStreamErrorIfStillSignedIn(error, uid, COL_MODEL_PAPERS)
                    throw error
                }
        )
    }

    fun observeAllLbaMaterials(): Flow<List<CloudLbaMaterial>> = flow {
        val uid = requireSignedInUser().first
        emitAll(
            db.collection(COL_LBA_MATERIALS)
                .snapshots()
                .map { snap ->
                    snap.documents.map { CloudLbaMaterial.fromSnapshot(it) }
                        .sortedWith(compareBy({ it.subject.ordinal }, { it.chapterNumber }, { it.title }))
                }
                .catch { error ->
                    logStreamErrorIfStillSignedIn(error, uid, COL_LBA_MATERIALS)
                    throw error
                }
        )
    }

    fun observeAllPyqPapers(): Flow<List<CloudPyqPaper>> = flow {
        val uid = requireSignedInUser().first
        emitAll(
            db.collection(COL_PYQ_PAPERS)
                .snapshots()
                .map { snap ->
                    snap.documents.map { CloudPyqPaper.fromSnapshot(it) }
                        .sortedWith(compareByDescending<CloudPyqPaper> { it.examinationYear }.thenBy { it.subject.ordinal })
                }
                .catch { error ->
                    logStreamErrorIfStillSignedIn(error, uid, COL_PYQ_PAPERS)
                    throw error
                }
        )
    }

    fun observeAllChapters(): Flow<List<CloudChapterRecord>> = flow {
        val uid = requireSignedInUser().first
        emitAll(
            db.collection(COL_CHAPTERS)
                .snapshots()
                .map { snap ->
                    snap.documents.map { CloudChapterRecord.fromSnapshot(it) }
                        .sortedWith(compareBy({ it.subject.ordinal }, { it.chapterNumber }))
                }
                .catch { error ->
                    logStreamErrorIfStillSignedIn(error, uid, COL_CHAPTERS)
                    throw error
                }
        )
    }

    fun observeAuditLogs(): Flow<List<UploadAuditLog>> = flow {
        val uid = requireSignedInUser().first
        emitAll(
            db.collection(COL_AUDIT_LOGS)
                .snapshots()
                .map { snap ->
                    snap.documents.map { UploadAuditLog.fromSnapshot(it) }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                        .take(100)
                }
                .catch { error ->
                    logStreamErrorIfStillSignedIn(error, uid, COL_AUDIT_LOGS)
                    throw error
                }
        )
    }

    // =========================================================================
    // ADMIN CRUD: MODEL QUESTION PAPERS (1–24)
    // =========================================================================

    suspend fun saveModelPaper(
        existingDocId: String?,
        paperNumber: Int,
        subject: SubjectId,
        title: String,
        academicYear: String,
        pdfUrl: String,
        answerKeyUrl: String,
        description: String,
        fileName: String,
        fileSizeBytes: Long,
        storagePath: String,
        status: PublicationStatus
    ): Result<String> {
        val cleanTitle = title.trim()
        val cleanYear = academicYear.trim().ifBlank { "2026-2027" }
        val cleanPdfUrl = pdfUrl.trim()
        val cleanKeyUrl = answerKeyUrl.trim()
        val cleanDesc = description.trim()

        if (paperNumber !in 1..24) return Result.failure(IllegalArgumentException("Model paper number must be between 1 and 24."))
        if (cleanTitle.isBlank() || cleanTitle.length > 160) return Result.failure(IllegalArgumentException("Paper title must be 1–160 characters."))
        if (cleanYear.length !in 4..20) return Result.failure(IllegalArgumentException("Academic year must be 4–20 characters."))
        if (!PdfFileUploader.isValidOptionalHttpsUrl(cleanPdfUrl)) return Result.failure(IllegalArgumentException("PDF URL must start with https://"))
        if (!PdfFileUploader.isValidOptionalHttpsUrl(cleanKeyUrl)) return Result.failure(IllegalArgumentException("Answer Key URL must start with https://"))
        if (status == PublicationStatus.PUBLISHED && !cleanPdfUrl.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("Upload a PDF file or provide a verified HTTPS PDF URL before publishing."))
        }

        val docId = existingDocId?.takeIf { it.isNotBlank() }
            ?: sanitizeDocId("model_paper_${paperNumber}_${subject.name.lowercase()}", "mp")
        val path = "$COL_MODEL_PAPERS/$docId"
        val isUpdate = !existingDocId.isNullOrBlank()

        return try {
            val (uid, email) = requireSignedInUser()
            val docRef = db.collection(COL_MODEL_PAPERS).document(docId)
            if (isUpdate) {
                val updateMap = mutableMapOf<String, Any>(
                    "paper_number" to paperNumber,
                    "subject" to subject.name,
                    "title" to cleanTitle,
                    "academic_year" to cleanYear,
                    "pdf_url" to cleanPdfUrl,
                    "answer_key_url" to cleanKeyUrl,
                    "description" to cleanDesc.take(2000),
                    "file_name" to fileName.take(255),
                    "file_size_bytes" to fileSizeBytes.coerceIn(0L, 52_428_800L),
                    "storage_path" to storagePath.take(512),
                    "publication_status" to status.name,
                    "updated_at" to FieldValue.serverTimestamp()
                )
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any>(
                    "paper_number" to paperNumber,
                    "subject" to subject.name,
                    "title" to cleanTitle,
                    "academic_year" to cleanYear,
                    "pdf_url" to cleanPdfUrl,
                    "answer_key_url" to cleanKeyUrl,
                    "description" to cleanDesc.take(2000),
                    "file_name" to fileName.take(255),
                    "file_size_bytes" to fileSizeBytes.coerceIn(0L, 52_428_800L),
                    "storage_path" to storagePath.take(512),
                    "publication_status" to status.name,
                    "uploaded_by_uid" to uid,
                    "upload_date" to FieldValue.serverTimestamp(),
                    "updated_at" to FieldValue.serverTimestamp()
                )
                docRef.set(createMap).await()
            }
            val auditAction = when {
                status == PublicationStatus.PUBLISHED -> "PUBLISH"
                status == PublicationStatus.ARCHIVED -> "ARCHIVE"
                isUpdate -> "UPDATE"
                else -> "CREATE"
            }
            recordAuditLog(auditAction, COL_MODEL_PAPERS, docId, uid, email, "SUCCESS", "Model Paper #$paperNumber (${subject.displayName}): $cleanTitle [${status.name}]")
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isUpdate) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateModelPaperStatus(paper: CloudModelPaper, newStatus: PublicationStatus): Result<Unit> {
        if (newStatus == PublicationStatus.PUBLISHED && !paper.pdfUrl.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("Attach a PDF before publishing Model Paper #${paper.paperNumber}."))
        }
        val path = "$COL_MODEL_PAPERS/${paper.documentId}"
        return try {
            val (uid, email) = requireSignedInUser()
            db.collection(COL_MODEL_PAPERS).document(paper.documentId).update(
                mapOf(
                    "publication_status" to newStatus.name,
                    "updated_at" to FieldValue.serverTimestamp()
                )
            ).await()
            val action = when (newStatus) {
                PublicationStatus.PUBLISHED -> "PUBLISH"
                PublicationStatus.DRAFT -> "UNPUBLISH"
                PublicationStatus.ARCHIVED -> "ARCHIVE"
            }
            recordAuditLog(action, COL_MODEL_PAPERS, paper.documentId, uid, email, "SUCCESS", "Set Model Paper #${paper.paperNumber} to ${newStatus.name}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteModelPaper(paper: CloudModelPaper): Result<Unit> {
        val path = "$COL_MODEL_PAPERS/${paper.documentId}"
        return try {
            val (uid, email) = requireSignedInUser()
            db.collection(COL_MODEL_PAPERS).document(paper.documentId).delete().await()
            PdfFileUploader.deleteStorageObjectIfPresent(paper.storagePath)
            recordAuditLog("DELETE", COL_MODEL_PAPERS, paper.documentId, uid, email, "SUCCESS", "Deleted Model Paper #${paper.paperNumber}: ${paper.title}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // =========================================================================
    // ADMIN CRUD: LBA MATERIALS (Chapter-wise)
    // =========================================================================

    suspend fun saveLbaMaterial(
        existingDocId: String?,
        subject: SubjectId,
        chapterId: String,
        chapterNumber: Int,
        chapterName: String,
        title: String,
        pdfUrl: String,
        questionsText: String,
        answersText: String,
        mcqsText: String,
        explanationsText: String,
        fileName: String,
        fileSizeBytes: Long,
        storagePath: String,
        status: PublicationStatus
    ): Result<String> {
        val cleanChapterId = sanitizeDocId(chapterId, "ch")
        val cleanChapterName = chapterName.trim()
        val cleanTitle = title.trim()
        val cleanPdfUrl = pdfUrl.trim()
        val cleanQ = questionsText.trim().take(12000)
        val cleanA = answersText.trim().take(12000)
        val cleanMcq = mcqsText.trim().take(12000)
        val cleanExp = explanationsText.trim().take(12000)

        if (cleanChapterName.isBlank() || cleanTitle.isBlank()) {
            return Result.failure(IllegalArgumentException("Chapter name and LBA title are required."))
        }
        if (!PdfFileUploader.isValidOptionalHttpsUrl(cleanPdfUrl)) {
            return Result.failure(IllegalArgumentException("PDF URL must start with https://"))
        }
        if (status == PublicationStatus.PUBLISHED && !cleanPdfUrl.startsWith("https://") && cleanQ.isBlank() && cleanMcq.isBlank()) {
            return Result.failure(IllegalArgumentException("Add an LBA PDF, questions, or MCQs before publishing."))
        }

        val docId = existingDocId?.takeIf { it.isNotBlank() }
            ?: sanitizeDocId("lba_${subject.name.lowercase()}_${cleanChapterId}_${System.currentTimeMillis() % 100000}", "lba")
        val path = "$COL_LBA_MATERIALS/$docId"
        val isUpdate = !existingDocId.isNullOrBlank()

        return try {
            val (uid, email) = requireSignedInUser()
            val docRef = db.collection(COL_LBA_MATERIALS).document(docId)
            if (isUpdate) {
                docRef.update(
                    mapOf(
                        "subject" to subject.name,
                        "chapter_id" to cleanChapterId,
                        "chapter_number" to chapterNumber.coerceIn(1, 50),
                        "chapter_name" to cleanChapterName.take(200),
                        "title" to cleanTitle.take(200),
                        "pdf_url" to cleanPdfUrl,
                        "questions_text" to cleanQ,
                        "answers_text" to cleanA,
                        "mcqs_text" to cleanMcq,
                        "explanations_text" to cleanExp,
                        "file_name" to fileName.take(255),
                        "file_size_bytes" to fileSizeBytes.coerceIn(0L, 52_428_800L),
                        "storage_path" to storagePath.take(512),
                        "publication_status" to status.name,
                        "updated_at" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "subject" to subject.name,
                        "chapter_id" to cleanChapterId,
                        "chapter_number" to chapterNumber.coerceIn(1, 50),
                        "chapter_name" to cleanChapterName.take(200),
                        "title" to cleanTitle.take(200),
                        "pdf_url" to cleanPdfUrl,
                        "questions_text" to cleanQ,
                        "answers_text" to cleanA,
                        "mcqs_text" to cleanMcq,
                        "explanations_text" to cleanExp,
                        "file_name" to fileName.take(255),
                        "file_size_bytes" to fileSizeBytes.coerceIn(0L, 52_428_800L),
                        "storage_path" to storagePath.take(512),
                        "publication_status" to status.name,
                        "uploaded_by_uid" to uid,
                        "upload_date" to FieldValue.serverTimestamp(),
                        "updated_at" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            recordAuditLog(
                if (status == PublicationStatus.PUBLISHED) "PUBLISH" else if (isUpdate) "UPDATE" else "CREATE",
                COL_LBA_MATERIALS,
                docId,
                uid,
                email,
                "SUCCESS",
                "LBA (${subject.displayName} Ch.$chapterNumber): $cleanTitle [${status.name}]"
            )
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isUpdate) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLbaStatus(material: CloudLbaMaterial, newStatus: PublicationStatus): Result<Unit> {
        if (newStatus == PublicationStatus.PUBLISHED && !material.pdfUrl.startsWith("https://") &&
            material.questionsText.isBlank() && material.mcqsText.isBlank()
        ) {
            return Result.failure(IllegalArgumentException("Add PDF, questions, or MCQs before publishing this LBA."))
        }
        val path = "$COL_LBA_MATERIALS/${material.documentId}"
        return try {
            val (uid, email) = requireSignedInUser()
            db.collection(COL_LBA_MATERIALS).document(material.documentId).update(
                mapOf("publication_status" to newStatus.name, "updated_at" to FieldValue.serverTimestamp())
            ).await()
            recordAuditLog(
                if (newStatus == PublicationStatus.PUBLISHED) "PUBLISH" else if (newStatus == PublicationStatus.ARCHIVED) "ARCHIVE" else "UNPUBLISH",
                COL_LBA_MATERIALS,
                material.documentId,
                uid,
                email,
                "SUCCESS",
                "Updated LBA '${material.title}' status to ${newStatus.name}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteLbaMaterial(material: CloudLbaMaterial): Result<Unit> {
        val path = "$COL_LBA_MATERIALS/${material.documentId}"
        return try {
            val (uid, email) = requireSignedInUser()
            db.collection(COL_LBA_MATERIALS).document(material.documentId).delete().await()
            PdfFileUploader.deleteStorageObjectIfPresent(material.storagePath)
            recordAuditLog("DELETE", COL_LBA_MATERIALS, material.documentId, uid, email, "SUCCESS", "Deleted LBA: ${material.title}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // =========================================================================
    // ADMIN CRUD: PREVIOUS YEAR QUESTION PAPERS (PYQ)
    // =========================================================================

    suspend fun savePyqPaper(
        existingDocId: String?,
        subject: SubjectId,
        examinationYear: Int,
        medium: String,
        title: String,
        pdfUrl: String,
        answerKeyUrl: String,
        solutionsText: String,
        fileName: String,
        fileSizeBytes: Long,
        storagePath: String,
        status: PublicationStatus
    ): Result<String> {
        val cleanTitle = title.trim()
        val cleanPdf = pdfUrl.trim()
        val cleanKey = answerKeyUrl.trim()
        val cleanSolutions = solutionsText.trim().take(15000)
        val safeMedium = medium.takeIf { it in CloudPyqPaper.ALLOWED_MEDIUMS } ?: "English"

        if (examinationYear !in 2015..2035) return Result.failure(IllegalArgumentException("Examination year must be between 2015 and 2035."))
        if (cleanTitle.isBlank()) return Result.failure(IllegalArgumentException("PYQ title is required."))
        if (!PdfFileUploader.isValidOptionalHttpsUrl(cleanPdf)) return Result.failure(IllegalArgumentException("PDF URL must start with https://"))
        if (!PdfFileUploader.isValidOptionalHttpsUrl(cleanKey)) return Result.failure(IllegalArgumentException("Answer Key URL must start with https://"))
        if (status == PublicationStatus.PUBLISHED && !cleanPdf.startsWith("https://") && cleanSolutions.isBlank()) {
            return Result.failure(IllegalArgumentException("Upload a PDF or add solutions before publishing this PYQ."))
        }

        val docId = existingDocId?.takeIf { it.isNotBlank() }
            ?: sanitizeDocId("pyq_${subject.name.lowercase()}_${examinationYear}_${safeMedium.lowercase()}_${System.currentTimeMillis() % 10000}", "pyq")
        val path = "$COL_PYQ_PAPERS/$docId"
        val isUpdate = !existingDocId.isNullOrBlank()

        return try {
            val (uid, email) = requireSignedInUser()
            val docRef = db.collection(COL_PYQ_PAPERS).document(docId)
            if (isUpdate) {
                docRef.update(
                    mapOf(
                        "subject" to subject.name,
                        "examination_year" to examinationYear,
                        "medium" to safeMedium,
                        "title" to cleanTitle.take(200),
                        "pdf_url" to cleanPdf,
                        "answer_key_url" to cleanKey,
                        "solutions_text" to cleanSolutions,
                        "file_name" to fileName.take(255),
                        "file_size_bytes" to fileSizeBytes.coerceIn(0L, 52_428_800L),
                        "storage_path" to storagePath.take(512),
                        "publication_status" to status.name,
                        "updated_at" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "subject" to subject.name,
                        "examination_year" to examinationYear,
                        "medium" to safeMedium,
                        "title" to cleanTitle.take(200),
                        "pdf_url" to cleanPdf,
                        "answer_key_url" to cleanKey,
                        "solutions_text" to cleanSolutions,
                        "file_name" to fileName.take(255),
                        "file_size_bytes" to fileSizeBytes.coerceIn(0L, 52_428_800L),
                        "storage_path" to storagePath.take(512),
                        "publication_status" to status.name,
                        "uploaded_by_uid" to uid,
                        "upload_date" to FieldValue.serverTimestamp(),
                        "updated_at" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            recordAuditLog(
                if (status == PublicationStatus.PUBLISHED) "PUBLISH" else if (isUpdate) "UPDATE" else "CREATE",
                COL_PYQ_PAPERS,
                docId,
                uid,
                email,
                "SUCCESS",
                "PYQ $examinationYear (${subject.displayName}, $safeMedium): $cleanTitle [${status.name}]"
            )
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isUpdate) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePyqStatus(paper: CloudPyqPaper, newStatus: PublicationStatus): Result<Unit> {
        if (newStatus == PublicationStatus.PUBLISHED && !paper.pdfUrl.startsWith("https://") && paper.solutionsText.isBlank()) {
            return Result.failure(IllegalArgumentException("Attach a PDF or written solutions before publishing."))
        }
        val path = "$COL_PYQ_PAPERS/${paper.documentId}"
        return try {
            val (uid, email) = requireSignedInUser()
            db.collection(COL_PYQ_PAPERS).document(paper.documentId).update(
                mapOf("publication_status" to newStatus.name, "updated_at" to FieldValue.serverTimestamp())
            ).await()
            recordAuditLog(
                if (newStatus == PublicationStatus.PUBLISHED) "PUBLISH" else if (newStatus == PublicationStatus.ARCHIVED) "ARCHIVE" else "UNPUBLISH",
                COL_PYQ_PAPERS,
                paper.documentId,
                uid,
                email,
                "SUCCESS",
                "Updated PYQ '${paper.title}' to ${newStatus.name}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePyqPaper(paper: CloudPyqPaper): Result<Unit> {
        val path = "$COL_PYQ_PAPERS/${paper.documentId}"
        return try {
            val (uid, email) = requireSignedInUser()
            db.collection(COL_PYQ_PAPERS).document(paper.documentId).delete().await()
            PdfFileUploader.deleteStorageObjectIfPresent(paper.storagePath)
            recordAuditLog("DELETE", COL_PYQ_PAPERS, paper.documentId, uid, email, "SUCCESS", "Deleted PYQ: ${paper.title}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // =========================================================================
    // ADMIN CRUD: TEXTBOOK CHAPTERS MANAGEMENT
    // =========================================================================

    suspend fun saveChapterRecord(
        existingDocId: String?,
        subject: SubjectId,
        chapterNumber: Int,
        unitGroup: String,
        title: String,
        chapterNotes: String,
        assignedMcqs: String,
        assignedLba: String,
        assignedPyqs: String,
        notesPdfUrl: String,
        fileName: String,
        fileSizeBytes: Long,
        storagePath: String,
        status: PublicationStatus
    ): Result<String> {
        val cleanTitle = title.trim()
        val cleanUnit = unitGroup.trim().ifBlank { "KTBS 2026–27" }
        val cleanPdf = notesPdfUrl.trim()

        if (chapterNumber !in 1..50) return Result.failure(IllegalArgumentException("Chapter number must be 1–50."))
        if (cleanTitle.isBlank()) return Result.failure(IllegalArgumentException("Chapter title is required."))
        if (!PdfFileUploader.isValidOptionalHttpsUrl(cleanPdf)) return Result.failure(IllegalArgumentException("Notes PDF URL must start with https://"))

        val docId = existingDocId?.takeIf { it.isNotBlank() }
            ?: sanitizeDocId("ch_${subject.name.lowercase()}_${chapterNumber}_${System.currentTimeMillis() % 10000}", "ch")
        val path = "$COL_CHAPTERS/$docId"
        val isUpdate = !existingDocId.isNullOrBlank()

        return try {
            val (uid, email) = requireSignedInUser()
            val docRef = db.collection(COL_CHAPTERS).document(docId)
            if (isUpdate) {
                docRef.update(
                    mapOf(
                        "subject" to subject.name,
                        "chapter_number" to chapterNumber,
                        "unit_group" to cleanUnit.take(120),
                        "title" to cleanTitle.take(200),
                        "chapter_notes" to chapterNotes.trim().take(15000),
                        "assigned_mcqs" to assignedMcqs.trim().take(8000),
                        "assigned_lba" to assignedLba.trim().take(8000),
                        "assigned_pyqs" to assignedPyqs.trim().take(8000),
                        "notes_pdf_url" to cleanPdf,
                        "file_name" to fileName.take(255),
                        "file_size_bytes" to fileSizeBytes.coerceIn(0L, 52_428_800L),
                        "storage_path" to storagePath.take(512),
                        "publication_status" to status.name,
                        "updated_at" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "subject" to subject.name,
                        "chapter_number" to chapterNumber,
                        "unit_group" to cleanUnit.take(120),
                        "title" to cleanTitle.take(200),
                        "chapter_notes" to chapterNotes.trim().take(15000),
                        "assigned_mcqs" to assignedMcqs.trim().take(8000),
                        "assigned_lba" to assignedLba.trim().take(8000),
                        "assigned_pyqs" to assignedPyqs.trim().take(8000),
                        "notes_pdf_url" to cleanPdf,
                        "file_name" to fileName.take(255),
                        "file_size_bytes" to fileSizeBytes.coerceIn(0L, 52_428_800L),
                        "storage_path" to storagePath.take(512),
                        "publication_status" to status.name,
                        "uploaded_by_uid" to uid,
                        "upload_date" to FieldValue.serverTimestamp(),
                        "updated_at" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            recordAuditLog(
                if (isUpdate) "UPDATE" else "CREATE",
                COL_CHAPTERS,
                docId,
                uid,
                email,
                "SUCCESS",
                "Chapter $chapterNumber (${subject.displayName}): $cleanTitle [${status.name}]"
            )
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isUpdate) OperationType.UPDATE else OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun swapChapterOrder(first: CloudChapterRecord, second: CloudChapterRecord): Result<Unit> {
        return try {
            val (uid, email) = requireSignedInUser()
            val batch = db.batch()
            val ref1 = db.collection(COL_CHAPTERS).document(first.documentId)
            val ref2 = db.collection(COL_CHAPTERS).document(second.documentId)
            batch.update(ref1, mapOf("chapter_number" to second.chapterNumber, "updated_at" to FieldValue.serverTimestamp()))
            batch.update(ref2, mapOf("chapter_number" to first.chapterNumber, "updated_at" to FieldValue.serverTimestamp()))
            batch.commit().await()
            recordAuditLog("UPDATE", COL_CHAPTERS, first.documentId, uid, email, "SUCCESS", "Reordered chapters #${first.chapterNumber} <-> #${second.chapterNumber}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "$COL_CHAPTERS/${first.documentId}")
            Result.failure(e)
        }
    }

    suspend fun deleteChapterRecord(chapter: CloudChapterRecord): Result<Unit> {
        val path = "$COL_CHAPTERS/${chapter.documentId}"
        return try {
            val (uid, email) = requireSignedInUser()
            db.collection(COL_CHAPTERS).document(chapter.documentId).delete().await()
            PdfFileUploader.deleteStorageObjectIfPresent(chapter.storagePath)
            recordAuditLog("DELETE", COL_CHAPTERS, chapter.documentId, uid, email, "SUCCESS", "Removed chapter #${chapter.chapterNumber}: ${chapter.title}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun logUploadFailure(collectionName: String, targetDocId: String, details: String) {
        runCatching {
            val (uid, email) = requireSignedInUser()
            recordAuditLog(
                action = "UPLOAD_FAILED",
                collectionName = collectionName,
                targetDocId = sanitizeDocId(targetDocId, "err"),
                adminUid = uid,
                adminEmail = email,
                status = "FAILED",
                details = details.take(900)
            )
        }
    }

    private suspend fun recordAuditLog(
        action: String,
        collectionName: String,
        targetDocId: String,
        adminUid: String,
        adminEmail: String,
        status: String,
        details: String
    ) {
        val logId = "log_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val path = "$COL_AUDIT_LOGS/$logId"
        try {
            db.collection(COL_AUDIT_LOGS).document(logId).set(
                mapOf(
                    "action" to action,
                    "collection_name" to collectionName,
                    "target_doc_id" to sanitizeDocId(targetDocId, "doc"),
                    "admin_uid" to adminUid,
                    "admin_email" to adminEmail.take(160),
                    "status" to status,
                    "details" to details.take(1000),
                    "created_at" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
        }
    }

    private fun logStreamErrorIfStillSignedIn(error: Throwable, expectedUid: String, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
    }
}
