package com.example.admin

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cloud.CloudChapterRecord
import com.example.data.cloud.CloudContentRepository
import com.example.data.cloud.CloudLbaMaterial
import com.example.data.cloud.CloudModelPaper
import com.example.data.cloud.CloudPyqPaper
import com.example.data.cloud.PdfFileUploader
import com.example.data.cloud.PublicationStatus
import com.example.data.cloud.UploadAuditLog
import com.example.data.cloud.UploadedPdfResult
import com.example.data.cloud.unwrapFirestoreError
import com.example.data.model.SubjectId
import com.example.data.repository.CurriculumRepository
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RecentUploadItem(
    val id: String,
    val category: String,
    val subject: SubjectId,
    val title: String,
    val status: PublicationStatus,
    val pdfUrl: String,
    val fileSizeBytes: Long,
    val updatedAt: Timestamp?
)

data class AdminDashboardMetrics(
    val totalModelPapers: Int = 0,
    val totalLbaMaterials: Int = 0,
    val totalPyqPapers: Int = 0,
    val totalCloudChapters: Int = 0,
    val totalSubjects: Int = SubjectId.entries.size,
    val publishedDocuments: Int = 0,
    val draftDocuments: Int = 0,
    val archivedDocuments: Int = 0,
    val failedUploads: Int = 0,
    val totalStorageBytes: Long = 0L,
    val filesBySubject: Map<SubjectId, Int> = emptyMap(),
    val recentUploads: List<RecentUploadItem> = emptyList()
)

data class UploadProgressState(
    val isUploading: Boolean = false,
    val progress: Float = 0f,
    val label: String = ""
)

data class AdminConsoleUiState(
    val isLoading: Boolean = true,
    val streamError: String? = null,
    val modelPapers: List<CloudModelPaper> = emptyList(),
    val lbaMaterials: List<CloudLbaMaterial> = emptyList(),
    val pyqPapers: List<CloudPyqPaper> = emptyList(),
    val chapters: List<CloudChapterRecord> = emptyList(),
    val auditLogs: List<UploadAuditLog> = emptyList(),
    val metrics: AdminDashboardMetrics = AdminDashboardMetrics(),
    val uploadProgress: UploadProgressState = UploadProgressState()
)

class AdminViewModel(
    private val cloudRepository: CloudContentRepository,
    val curriculumRepository: CurriculumRepository,
    val adminUid: String,
    val adminEmail: String
) : ViewModel() {

    private val _uploadProgress = MutableStateFlow(UploadProgressState())
    val uploadProgress: StateFlow<UploadProgressState> = _uploadProgress.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _streamError = MutableStateFlow<String?>(null)

    private val modelPapersFlow = cloudRepository.observeAllModelPapers()
        .catch { err ->
            val root = err.unwrapFirestoreError()
            Log.w(TAG, "Error observing model_papers", root)
            _streamError.value = root.localizedMessage ?: "Failed to load model papers."
            emit(emptyList())
        }

    private val lbaFlow = cloudRepository.observeAllLbaMaterials()
        .catch { err ->
            val root = err.unwrapFirestoreError()
            Log.w(TAG, "Error observing lba_materials", root)
            _streamError.value = root.localizedMessage ?: "Failed to load LBA materials."
            emit(emptyList())
        }

    private val pyqFlow = cloudRepository.observeAllPyqPapers()
        .catch { err ->
            val root = err.unwrapFirestoreError()
            Log.w(TAG, "Error observing pyq_papers", root)
            _streamError.value = root.localizedMessage ?: "Failed to load PYQ papers."
            emit(emptyList())
        }

    private val chaptersFlow = cloudRepository.observeAllChapters()
        .catch { err ->
            val root = err.unwrapFirestoreError()
            Log.w(TAG, "Error observing chapters", root)
            _streamError.value = root.localizedMessage ?: "Failed to load chapters."
            emit(emptyList())
        }

    private val auditLogsFlow = cloudRepository.observeAuditLogs()
        .catch { err ->
            val root = err.unwrapFirestoreError()
            Log.w(TAG, "Error observing upload_audit_logs", root)
            emit(emptyList())
        }

    private val coreCollectionsFlow = combine(
        modelPapersFlow,
        lbaFlow,
        pyqFlow,
        chaptersFlow,
        auditLogsFlow
    ) { models, lbas, pyqs, chapters, logs ->
        CollectionsSnapshot(models, lbas, pyqs, chapters, logs)
    }

    val uiState: StateFlow<AdminConsoleUiState> = combine(
        coreCollectionsFlow,
        _uploadProgress,
        _streamError
    ) { snap, uploadState, err ->
        val allStatuses = snap.models.map { it.publicationStatus } +
            snap.lbas.map { it.publicationStatus } +
            snap.pyqs.map { it.publicationStatus } +
            snap.chapters.map { it.publicationStatus }

        val storageTotal = snap.models.sumOf { it.fileSizeBytes } +
            snap.lbas.sumOf { it.fileSizeBytes } +
            snap.pyqs.sumOf { it.fileSizeBytes } +
            snap.chapters.sumOf { it.fileSizeBytes }

        val bySubject = SubjectId.entries.associateWith { subj ->
            snap.models.count { it.subject == subj } +
                snap.lbas.count { it.subject == subj } +
                snap.pyqs.count { it.subject == subj }
        }

        val recent = (
            snap.models.map {
                RecentUploadItem(it.documentId, "Model Paper #${it.paperNumber}", it.subject, it.title, it.publicationStatus, it.pdfUrl, it.fileSizeBytes, it.updatedAt ?: it.uploadDate)
            } + snap.lbas.map {
                RecentUploadItem(it.documentId, "LBA • Ch.${it.chapterNumber}", it.subject, it.title, it.publicationStatus, it.pdfUrl, it.fileSizeBytes, it.updatedAt ?: it.uploadDate)
            } + snap.pyqs.map {
                RecentUploadItem(it.documentId, "PYQ ${it.examinationYear}", it.subject, it.title, it.publicationStatus, it.pdfUrl, it.fileSizeBytes, it.updatedAt ?: it.uploadDate)
            }
            ).sortedByDescending { it.updatedAt?.seconds ?: 0L }.take(8)

        val metrics = AdminDashboardMetrics(
            totalModelPapers = snap.models.size,
            totalLbaMaterials = snap.lbas.size,
            totalPyqPapers = snap.pyqs.size,
            totalCloudChapters = snap.chapters.size,
            totalSubjects = SubjectId.entries.size,
            publishedDocuments = allStatuses.count { it == PublicationStatus.PUBLISHED },
            draftDocuments = allStatuses.count { it == PublicationStatus.DRAFT },
            archivedDocuments = allStatuses.count { it == PublicationStatus.ARCHIVED },
            failedUploads = snap.logs.count { it.status == "FAILED" },
            totalStorageBytes = storageTotal,
            filesBySubject = bySubject,
            recentUploads = recent
        )

        AdminConsoleUiState(
            isLoading = false,
            streamError = err,
            modelPapers = snap.models,
            lbaMaterials = snap.lbas,
            pyqPapers = snap.pyqs,
            chapters = snap.chapters,
            auditLogs = snap.logs,
            metrics = metrics,
            uploadProgress = uploadState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = AdminConsoleUiState(isLoading = true)
    )

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearStreamError() {
        _streamError.value = null
    }

    fun uploadPdfAndCallback(
        context: Context,
        uri: Uri,
        categoryFolder: String,
        subject: SubjectId,
        documentKey: String,
        onUploaded: (UploadedPdfResult) -> Unit
    ) {
        viewModelScope.launch {
            _uploadProgress.value = UploadProgressState(
                isUploading = true,
                progress = 0.05f,
                label = "Validating & uploading PDF…"
            )
            val result = PdfFileUploader.uploadPdfToFirebaseStorage(
                context = context,
                uri = uri,
                categoryFolder = categoryFolder,
                subjectFolder = subject.name.lowercase(),
                documentId = documentKey,
                onProgress = { p ->
                    _uploadProgress.value = UploadProgressState(
                        isUploading = true,
                        progress = p,
                        label = "Uploading PDF… ${(p * 100).toInt()}%"
                    )
                }
            )
            _uploadProgress.value = UploadProgressState()
            result.fold(
                onSuccess = { uploaded ->
                    _snackbarMessage.value = "PDF uploaded (${PdfFileUploader.formatFileSize(uploaded.fileSizeBytes)}). Tap Save/Publish to sync."
                    onUploaded(uploaded)
                },
                onFailure = { error ->
                    val msg = error.localizedMessage ?: "PDF upload failed."
                    _snackbarMessage.value = msg
                    cloudRepository.logUploadFailure(categoryFolder, documentKey, msg)
                }
            )
        }
    }

    // --- Model Paper Actions ---
    fun saveModelPaper(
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
        status: PublicationStatus,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            val result = cloudRepository.saveModelPaper(
                existingDocId, paperNumber, subject, title, academicYear,
                pdfUrl, answerKeyUrl, description, fileName, fileSizeBytes, storagePath, status
            )
            result.fold(
                onSuccess = {
                    _snackbarMessage.value = if (status == PublicationStatus.PUBLISHED) {
                        "Model Paper #$paperNumber published live to students!"
                    } else {
                        "Model Paper #$paperNumber saved as ${status.label}."
                    }
                    onSaved()
                },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Failed to save model paper." }
            )
        }
    }

    fun updateModelPaperStatus(paper: CloudModelPaper, status: PublicationStatus) {
        viewModelScope.launch {
            cloudRepository.updateModelPaperStatus(paper, status).fold(
                onSuccess = { _snackbarMessage.value = "Model Paper #${paper.paperNumber} marked ${status.label}." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Status update failed." }
            )
        }
    }

    fun deleteModelPaper(paper: CloudModelPaper) {
        viewModelScope.launch {
            cloudRepository.deleteModelPaper(paper).fold(
                onSuccess = { _snackbarMessage.value = "Deleted Model Paper #${paper.paperNumber}." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Delete failed." }
            )
        }
    }

    // --- LBA Actions ---
    fun saveLbaMaterial(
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
        status: PublicationStatus,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            cloudRepository.saveLbaMaterial(
                existingDocId, subject, chapterId, chapterNumber, chapterName, title,
                pdfUrl, questionsText, answersText, mcqsText, explanationsText,
                fileName, fileSizeBytes, storagePath, status
            ).fold(
                onSuccess = {
                    _snackbarMessage.value = "LBA material saved (${status.label})."
                    onSaved()
                },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Failed to save LBA material." }
            )
        }
    }

    fun updateLbaStatus(material: CloudLbaMaterial, status: PublicationStatus) {
        viewModelScope.launch {
            cloudRepository.updateLbaStatus(material, status).fold(
                onSuccess = { _snackbarMessage.value = "LBA marked ${status.label}." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Status update failed." }
            )
        }
    }

    fun deleteLbaMaterial(material: CloudLbaMaterial) {
        viewModelScope.launch {
            cloudRepository.deleteLbaMaterial(material).fold(
                onSuccess = { _snackbarMessage.value = "Deleted LBA '${material.title}'." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Delete failed." }
            )
        }
    }

    // --- PYQ Actions ---
    fun savePyqPaper(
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
        status: PublicationStatus,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            cloudRepository.savePyqPaper(
                existingDocId, subject, examinationYear, medium, title,
                pdfUrl, answerKeyUrl, solutionsText, fileName, fileSizeBytes, storagePath, status
            ).fold(
                onSuccess = {
                    _snackbarMessage.value = "PYQ ($examinationYear) saved (${status.label})."
                    onSaved()
                },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Failed to save PYQ." }
            )
        }
    }

    fun updatePyqStatus(paper: CloudPyqPaper, status: PublicationStatus) {
        viewModelScope.launch {
            cloudRepository.updatePyqStatus(paper, status).fold(
                onSuccess = { _snackbarMessage.value = "PYQ marked ${status.label}." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Status update failed." }
            )
        }
    }

    fun deletePyqPaper(paper: CloudPyqPaper) {
        viewModelScope.launch {
            cloudRepository.deletePyqPaper(paper).fold(
                onSuccess = { _snackbarMessage.value = "Deleted PYQ '${paper.title}'." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Delete failed." }
            )
        }
    }

    // --- Textbook Chapter Actions ---
    fun saveChapter(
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
        status: PublicationStatus,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            cloudRepository.saveChapterRecord(
                existingDocId, subject, chapterNumber, unitGroup, title,
                chapterNotes, assignedMcqs, assignedLba, assignedPyqs,
                notesPdfUrl, fileName, fileSizeBytes, storagePath, status
            ).fold(
                onSuccess = {
                    _snackbarMessage.value = "Chapter #$chapterNumber saved (${status.label})."
                    onSaved()
                },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Failed to save chapter." }
            )
        }
    }

    fun swapChapters(first: CloudChapterRecord, second: CloudChapterRecord) {
        viewModelScope.launch {
            cloudRepository.swapChapterOrder(first, second).fold(
                onSuccess = { _snackbarMessage.value = "Chapter order updated." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Reorder failed." }
            )
        }
    }

    fun deleteChapter(chapter: CloudChapterRecord) {
        viewModelScope.launch {
            cloudRepository.deleteChapterRecord(chapter).fold(
                onSuccess = { _snackbarMessage.value = "Removed chapter '${chapter.title}'." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Delete failed." }
            )
        }
    }

    /**
     * Imports verified 2026-27 KTBS textbook chapters for a subject into Firestore
     * directly from CurriculumRepository without inventing any chapter names.
     */
    fun seedVerifiedSubjectChapters(subject: SubjectId) {
        viewModelScope.launch {
            val verified = curriculumRepository.chaptersForSubject(subject)
            val existingIds = uiState.value.chapters.map { it.documentId }.toSet()
            var imported = 0
            for (ch in verified) {
                if (existingIds.contains(ch.id)) continue
                val res = cloudRepository.saveChapterRecord(
                    existingDocId = null,
                    subject = ch.subjectId,
                    chapterNumber = ch.chapterNumber,
                    unitGroup = ch.unitGroup,
                    title = ch.title,
                    chapterNotes = ch.overview + "\n\n" + ch.revisionNotes.joinToString("\n• ", prefix = "• "),
                    assignedMcqs = curriculumRepository.mcqsForFilter(chapterId = ch.id).joinToString(", ") { it.id },
                    assignedLba = ch.lbaMaterial?.title.orEmpty(),
                    assignedPyqs = "",
                    notesPdfUrl = "",
                    fileName = "",
                    fileSizeBytes = 0L,
                    storagePath = "",
                    status = PublicationStatus.PUBLISHED
                )
                if (res.isSuccess) imported++
            }
            _snackbarMessage.value = if (imported > 0) {
                "Synced $imported verified 2026–27 KTBS ${subject.displayName} chapters to cloud."
            } else {
                "All verified ${subject.displayName} chapters are already synced."
            }
        }
    }

    private data class CollectionsSnapshot(
        val models: List<CloudModelPaper>,
        val lbas: List<CloudLbaMaterial>,
        val pyqs: List<CloudPyqPaper>,
        val chapters: List<CloudChapterRecord>,
        val logs: List<UploadAuditLog>
    )

    companion object {
        private const val TAG = "AdminViewModel"
    }
}
