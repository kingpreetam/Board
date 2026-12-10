package com.example.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudChapterRecord
import com.example.data.cloud.PublicationStatus
import com.example.data.model.SubjectId
import com.example.ui.components.PdfPreviewSource

@Composable
fun AdminChaptersScreen(
    uiState: AdminConsoleUiState,
    viewModel: AdminViewModel,
    onPreviewPdf: (PdfPreviewSource) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubject by remember { mutableStateOf(SubjectId.MATHEMATICS) }
    var editingChapter by remember { mutableStateOf<CloudChapterRecord?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CloudChapterRecord?>(null) }

    val subjectCloudChapters = remember(uiState.chapters, selectedSubject) {
        uiState.chapters.filter { it.subject == selectedSubject }.sortedBy { it.chapterNumber }
    }
    val verifiedKtbsCount = remember(selectedSubject) {
        viewModel.curriculumRepository.chaptersForSubject(selectedSubject).size
    }

    if (pendingDelete != null) {
        val target = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Remove Chapter?") },
            text = { Text("Remove Chapter ${target.chapterNumber}: '${target.title}' from cloud chapter records?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteChapter(target)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }

    if (showCreateDialog || editingChapter != null) {
        ChapterEditorDialog(
            existing = editingChapter,
            defaultSubject = editingChapter?.subject ?: selectedSubject,
            nextChapterNumber = (subjectCloudChapters.maxOfOrNull { it.chapterNumber } ?: 0) + 1,
            uploadProgress = uiState.uploadProgress,
            viewModel = viewModel,
            onPreviewPdf = onPreviewPdf,
            onDismiss = {
                showCreateDialog = false
                editingChapter = null
            }
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_chapters_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingChapter = null
                    showCreateDialog = true
                },
                modifier = Modifier.testTag("admin_add_chapter_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Textbook Chapter")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Textbook Chapter Management", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = "Manage verified Karnataka SSLC 2026–27 KTBS chapters, reorder sequences, upload chapter notes PDFs, and assign MCQs/LBA/PYQs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SubjectId.entries.forEach { subj ->
                        val count = uiState.chapters.count { it.subject == subj }
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { selectedSubject = subj },
                            label = { Text("${subj.shortName} ($count)") }
                        )
                    }
                }
            }

            // One-tap Verified 2026-27 KTBS Sync Card (Never invents chapter names!)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Verified KTBS 2026–27 Syllabus ($verifiedKtbsCount chapters)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Import official ${selectedSubject.displayName} chapters directly from verified curriculum data.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.seedVerifiedSubjectChapters(selectedSubject) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("admin_seed_ktbs_chapters_btn")
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sync")
                        }
                    }
                }
            }

            if (subjectCloudChapters.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "No cloud chapter overrides yet for ${selectedSubject.displayName}. Tap 'Sync' above to populate verified KTBS 2026–27 chapters or tap '+' to add a chapter.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(subjectCloudChapters, key = { _, ch -> ch.documentId }) { index, ch ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Chapter ${ch.chapterNumber} • ${ch.unitGroup}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(ch.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                StatusPill(status = ch.publicationStatus)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        if (index > 0) viewModel.swapChapters(ch, subjectCloudChapters[index - 1])
                                    },
                                    enabled = index > 0
                                ) { Icon(Icons.Filled.ArrowUpward, contentDescription = "Move chapter up") }
                                IconButton(
                                    onClick = {
                                        if (index < subjectCloudChapters.lastIndex) viewModel.swapChapters(ch, subjectCloudChapters[index + 1])
                                    },
                                    enabled = index < subjectCloudChapters.lastIndex
                                ) { Icon(Icons.Filled.ArrowDownward, contentDescription = "Move chapter down") }
                                if (ch.notesPdfUrl.startsWith("https://")) {
                                    OutlinedButton(
                                        onClick = { onPreviewPdf(PdfPreviewSource.RemoteUrl(ch.notesPdfUrl, ch.title)) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Notes PDF")
                                    }
                                }
                                Spacer(Modifier.weight(1f))
                                IconButton(onClick = { editingChapter = ch }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit chapter")
                                }
                                IconButton(onClick = { pendingDelete = ch }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove chapter", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterEditorDialog(
    existing: CloudChapterRecord?,
    defaultSubject: SubjectId,
    nextChapterNumber: Int,
    uploadProgress: UploadProgressState,
    viewModel: AdminViewModel,
    onPreviewPdf: (PdfPreviewSource) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var subject by remember(existing, defaultSubject) { mutableStateOf(existing?.subject ?: defaultSubject) }
    var numberText by remember(existing, nextChapterNumber) { mutableStateOf((existing?.chapterNumber ?: nextChapterNumber).toString()) }
    var unitGroup by remember(existing) { mutableStateOf(existing?.unitGroup ?: "KTBS 2026–27") }
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var chapterNotes by remember(existing) { mutableStateOf(existing?.chapterNotes.orEmpty()) }
    var assignedMcqs by remember(existing) { mutableStateOf(existing?.assignedMcqs.orEmpty()) }
    var assignedLba by remember(existing) { mutableStateOf(existing?.assignedLba.orEmpty()) }
    var assignedPyqs by remember(existing) { mutableStateOf(existing?.assignedPyqs.orEmpty()) }
    var notesPdfUrl by remember(existing) { mutableStateOf(existing?.notesPdfUrl.orEmpty()) }
    var fileName by remember(existing) { mutableStateOf(existing?.fileName.orEmpty()) }
    var fileSizeBytes by remember(existing) { mutableLongStateOf(existing?.fileSizeBytes ?: 0L) }
    var storagePath by remember(existing) { mutableStateOf(existing?.storagePath.orEmpty()) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pickedUri = uri
            viewModel.uploadPdfAndCallback(
                context = context,
                uri = uri,
                categoryFolder = "chapter_notes",
                subject = subject,
                documentKey = "ch_${numberText.ifBlank { "1" }}"
            ) { uploaded ->
                notesPdfUrl = uploaded.downloadUrl
                fileName = uploaded.fileName
                fileSizeBytes = uploaded.fileSizeBytes
                storagePath = uploaded.storagePath
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Textbook Chapter" else "Edit Chapter #${existing.chapterNumber}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SubjectId.entries.forEach { subj ->
                        FilterChip(selected = subject == subj, onClick = { subject = subj }, label = { Text(subj.shortName) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = numberText,
                        onValueChange = { numberText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Ch #") },
                        singleLine = true,
                        modifier = Modifier.width(84.dp)
                    )
                    OutlinedTextField(
                        value = unitGroup,
                        onValueChange = { unitGroup = it.take(120) },
                        label = { Text("Unit / Part") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(200) },
                    label = { Text("Verified Chapter Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = chapterNotes,
                    onValueChange = { chapterNotes = it.take(15000) },
                    label = { Text("Chapter Study Notes") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                if (uploadProgress.isUploading) {
                    Text(uploadProgress.label, style = MaterialTheme.typography.labelSmall)
                    LinearProgressIndicator(progress = { uploadProgress.progress }, modifier = Modifier.fillMaxWidth())
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                        enabled = !uploadProgress.isUploading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Notes PDF")
                    }
                    if (pickedUri != null || notesPdfUrl.startsWith("https://")) {
                        OutlinedButton(onClick = {
                            onPreviewPdf(
                                if (pickedUri != null) PdfPreviewSource.LocalUri(pickedUri!!, title)
                                else PdfPreviewSource.RemoteUrl(notesPdfUrl, title)
                            )
                        }) { Text("Preview") }
                    }
                }
                OutlinedTextField(
                    value = notesPdfUrl,
                    onValueChange = { notesPdfUrl = it.trim() },
                    label = { Text("Chapter Notes HTTPS PDF URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = assignedMcqs,
                    onValueChange = { assignedMcqs = it.take(8000) },
                    label = { Text("Assigned MCQs") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = assignedLba,
                    onValueChange = { assignedLba = it.take(8000) },
                    label = { Text("Assigned LBA Questions") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = assignedPyqs,
                    onValueChange = { assignedPyqs = it.take(8000) },
                    label = { Text("Assigned PYQs") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        viewModel.saveChapter(
                            existingDocId = existing?.documentId,
                            subject = subject,
                            chapterNumber = numberText.toIntOrNull() ?: nextChapterNumber,
                            unitGroup = unitGroup,
                            title = title,
                            chapterNotes = chapterNotes,
                            assignedMcqs = assignedMcqs,
                            assignedLba = assignedLba,
                            assignedPyqs = assignedPyqs,
                            notesPdfUrl = notesPdfUrl,
                            fileName = fileName,
                            fileSizeBytes = fileSizeBytes,
                            storagePath = storagePath,
                            status = PublicationStatus.DRAFT,
                            onSaved = onDismiss
                        )
                    },
                    enabled = !uploadProgress.isUploading
                ) { Text("Draft") }
                Button(
                    onClick = {
                        viewModel.saveChapter(
                            existingDocId = existing?.documentId,
                            subject = subject,
                            chapterNumber = numberText.toIntOrNull() ?: nextChapterNumber,
                            unitGroup = unitGroup,
                            title = title,
                            chapterNotes = chapterNotes,
                            assignedMcqs = assignedMcqs,
                            assignedLba = assignedLba,
                            assignedPyqs = assignedPyqs,
                            notesPdfUrl = notesPdfUrl,
                            fileName = fileName,
                            fileSizeBytes = fileSizeBytes,
                            storagePath = storagePath,
                            status = PublicationStatus.PUBLISHED,
                            onSaved = onDismiss
                        )
                    },
                    enabled = !uploadProgress.isUploading
                ) { Text("Publish") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
