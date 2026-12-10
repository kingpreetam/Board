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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Publish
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
import com.example.data.cloud.CloudLbaMaterial
import com.example.data.cloud.PublicationStatus
import com.example.data.model.SubjectId
import com.example.ui.components.PdfPreviewSource

@Composable
fun AdminLbaScreen(
    uiState: AdminConsoleUiState,
    viewModel: AdminViewModel,
    onPreviewPdf: (PdfPreviewSource) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubject by remember { mutableStateOf(SubjectId.MATHEMATICS) }
    var editingMaterial by remember { mutableStateOf<CloudLbaMaterial?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CloudLbaMaterial?>(null) }

    val subjectMaterials = remember(uiState.lbaMaterials, selectedSubject) {
        uiState.lbaMaterials.filter { it.subject == selectedSubject }
            .sortedWith(compareBy({ it.chapterNumber }, { it.title }))
    }

    if (pendingDelete != null) {
        val target = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete LBA Material?") },
            text = { Text("Remove '${target.title}' (Chapter ${target.chapterNumber}: ${target.chapterName}) from cloud storage and student view?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteLbaMaterial(target)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }

    if (showCreateDialog || editingMaterial != null) {
        LbaEditorDialog(
            existing = editingMaterial,
            defaultSubject = editingMaterial?.subject ?: selectedSubject,
            uploadProgress = uiState.uploadProgress,
            viewModel = viewModel,
            onPreviewPdf = onPreviewPdf,
            onDismiss = {
                showCreateDialog = false
                editingMaterial = null
            }
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_lba_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingMaterial = null
                    showCreateDialog = true
                },
                modifier = Modifier.testTag("admin_add_lba_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add LBA Material")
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
                Text("LBA Material Management", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = "Organize Lesson-Based Assessment PDFs, competency questions, answers, MCQs & explanations chapter-wise.",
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
                        val count = uiState.lbaMaterials.count { it.subject == subj }
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { selectedSubject = subj },
                            label = { Text("${subj.shortName} ($count)") }
                        )
                    }
                }
            }

            if (subjectMaterials.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "No cloud LBA materials uploaded for ${selectedSubject.displayName} yet. Tap '+' to add chapter-wise LBA PDFs, questions, MCQs, and explanations.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(subjectMaterials, key = { it.documentId }) { item ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ch. ${item.chapterNumber} • ${item.chapterName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                StatusPill(status = item.publicationStatus)
                            }

                            val badges = buildList {
                                if (item.pdfUrl.startsWith("https://")) add("PDF Attached")
                                if (item.questionsText.isNotBlank()) add("Q&A")
                                if (item.mcqsText.isNotBlank()) add("MCQs")
                                if (item.explanationsText.isNotBlank()) add("Explanations")
                            }.joinToString(" • ")
                            if (badges.isNotBlank()) {
                                Text(badges, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (item.pdfUrl.startsWith("https://")) {
                                    OutlinedButton(
                                        onClick = { onPreviewPdf(PdfPreviewSource.RemoteUrl(item.pdfUrl, item.title)) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Preview")
                                    }
                                }
                                if (item.publicationStatus != PublicationStatus.PUBLISHED) {
                                    Button(
                                        onClick = { viewModel.updateLbaStatus(item, PublicationStatus.PUBLISHED) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Filled.Publish, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Publish")
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { viewModel.updateLbaStatus(item, PublicationStatus.DRAFT) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) { Text("Unpublish") }
                                }
                                Spacer(Modifier.weight(1f))
                                IconButton(onClick = { editingMaterial = item }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit LBA material")
                                }
                                IconButton(onClick = { pendingDelete = item }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete LBA material", tint = MaterialTheme.colorScheme.error)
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
private fun LbaEditorDialog(
    existing: CloudLbaMaterial?,
    defaultSubject: SubjectId,
    uploadProgress: UploadProgressState,
    viewModel: AdminViewModel,
    onPreviewPdf: (PdfPreviewSource) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var subject by remember(existing, defaultSubject) { mutableStateOf(existing?.subject ?: defaultSubject) }
    val verifiedChapters = remember(subject) { viewModel.curriculumRepository.chaptersForSubject(subject) }
    var chapterId by remember(existing, subject) {
        mutableStateOf(existing?.chapterId?.ifBlank { null } ?: verifiedChapters.firstOrNull()?.id ?: "${subject.name.lowercase()}_ch_01")
    }
    var chapterNumberText by remember(existing, subject) {
        mutableStateOf((existing?.chapterNumber ?: verifiedChapters.firstOrNull()?.chapterNumber ?: 1).toString())
    }
    var chapterName by remember(existing, subject) {
        mutableStateOf(existing?.chapterName?.ifBlank { null } ?: verifiedChapters.firstOrNull()?.title.orEmpty())
    }
    var title by remember(existing) { mutableStateOf(existing?.title ?: "LBA Competency Worksheet") }
    var pdfUrl by remember(existing) { mutableStateOf(existing?.pdfUrl.orEmpty()) }
    var questionsText by remember(existing) { mutableStateOf(existing?.questionsText.orEmpty()) }
    var answersText by remember(existing) { mutableStateOf(existing?.answersText.orEmpty()) }
    var mcqsText by remember(existing) { mutableStateOf(existing?.mcqsText.orEmpty()) }
    var explanationsText by remember(existing) { mutableStateOf(existing?.explanationsText.orEmpty()) }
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
                categoryFolder = "lba_materials",
                subject = subject,
                documentKey = chapterId
            ) { uploaded ->
                pdfUrl = uploaded.downloadUrl
                fileName = uploaded.fileName
                fileSizeBytes = uploaded.fileSizeBytes
                storagePath = uploaded.storagePath
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add LBA Material" else "Edit LBA Material") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Subject", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SubjectId.entries.forEach { subj ->
                        FilterChip(
                            selected = subject == subj,
                            onClick = {
                                subject = subj
                                val first = viewModel.curriculumRepository.chaptersForSubject(subj).firstOrNull()
                                if (first != null) {
                                    chapterId = first.id
                                    chapterNumberText = first.chapterNumber.toString()
                                    chapterName = first.title
                                }
                            },
                            label = { Text(subj.shortName) }
                        )
                    }
                }

                Text("Verified 2026–27 KTBS Chapters (Tap to select)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    verifiedChapters.forEach { ch ->
                        FilterChip(
                            selected = chapterId == ch.id,
                            onClick = {
                                chapterId = ch.id
                                chapterNumberText = ch.chapterNumber.toString()
                                chapterName = ch.title
                            },
                            label = { Text("Ch.${ch.chapterNumber}: ${ch.title.take(18)}") }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chapterNumberText,
                        onValueChange = { chapterNumberText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Ch #") },
                        singleLine = true,
                        modifier = Modifier.width(86.dp)
                    )
                    OutlinedTextField(
                        value = chapterName,
                        onValueChange = { chapterName = it.take(200) },
                        label = { Text("Chapter Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(200) },
                    label = { Text("LBA Document Title") },
                    singleLine = true,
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
                        Text(if (pdfUrl.isBlank()) "Upload LBA PDF" else "Replace PDF")
                    }
                    if (pickedUri != null || pdfUrl.startsWith("https://")) {
                        OutlinedButton(onClick = {
                            onPreviewPdf(
                                if (pickedUri != null) PdfPreviewSource.LocalUri(pickedUri!!, title)
                                else PdfPreviewSource.RemoteUrl(pdfUrl, title)
                            )
                        }) { Text("Preview") }
                    }
                }

                OutlinedTextField(
                    value = pdfUrl,
                    onValueChange = { pdfUrl = it.trim() },
                    label = { Text("Verified HTTPS LBA PDF URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = questionsText,
                    onValueChange = { questionsText = it.take(12000) },
                    label = { Text("LBA Questions") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = answersText,
                    onValueChange = { answersText = it.take(12000) },
                    label = { Text("Model Answers") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mcqsText,
                    onValueChange = { mcqsText = it.take(12000) },
                    label = { Text("Competency MCQs") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = explanationsText,
                    onValueChange = { explanationsText = it.take(12000) },
                    label = { Text("Concept Explanations") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        viewModel.saveLbaMaterial(
                            existingDocId = existing?.documentId,
                            subject = subject,
                            chapterId = chapterId,
                            chapterNumber = chapterNumberText.toIntOrNull() ?: 1,
                            chapterName = chapterName,
                            title = title,
                            pdfUrl = pdfUrl,
                            questionsText = questionsText,
                            answersText = answersText,
                            mcqsText = mcqsText,
                            explanationsText = explanationsText,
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
                        viewModel.saveLbaMaterial(
                            existingDocId = existing?.documentId,
                            subject = subject,
                            chapterId = chapterId,
                            chapterNumber = chapterNumberText.toIntOrNull() ?: 1,
                            chapterName = chapterName,
                            title = title,
                            pdfUrl = pdfUrl,
                            questionsText = questionsText,
                            answersText = answersText,
                            mcqsText = mcqsText,
                            explanationsText = explanationsText,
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
