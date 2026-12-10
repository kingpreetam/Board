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
import com.example.data.cloud.CloudPyqPaper
import com.example.data.cloud.PublicationStatus
import com.example.data.model.SubjectId
import com.example.ui.components.PdfPreviewSource

@Composable
fun AdminPyqScreen(
    uiState: AdminConsoleUiState,
    viewModel: AdminViewModel,
    onPreviewPdf: (PdfPreviewSource) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubject by remember { mutableStateOf<SubjectId?>(null) }
    var editingPaper by remember { mutableStateOf<CloudPyqPaper?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CloudPyqPaper?>(null) }

    val filtered = remember(uiState.pyqPapers, selectedSubject) {
        uiState.pyqPapers.filter { selectedSubject == null || it.subject == selectedSubject }
            .sortedByDescending { it.examinationYear }
    }

    if (pendingDelete != null) {
        val target = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete PYQ Paper?") },
            text = { Text("Permanently delete '${target.title}' (${target.examinationYear})?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePyqPaper(target)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }

    if (showCreateDialog || editingPaper != null) {
        PyqEditorDialog(
            existing = editingPaper,
            uploadProgress = uiState.uploadProgress,
            viewModel = viewModel,
            onPreviewPdf = onPreviewPdf,
            onDismiss = {
                showCreateDialog = false
                editingPaper = null
            }
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_pyq_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingPaper = null
                    showCreateDialog = true
                },
                modifier = Modifier.testTag("admin_add_pyq_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add PYQ Paper")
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
                Text("Previous Year Question Papers (PYQ)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = "Manage multi-year KSEAB SSLC board papers, medium variants, answer keys, and step-by-step solutions.",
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
                    FilterChip(
                        selected = selectedSubject == null,
                        onClick = { selectedSubject = null },
                        label = { Text("All (${uiState.pyqPapers.size})") }
                    )
                    SubjectId.entries.forEach { subj ->
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { selectedSubject = subj },
                            label = { Text(subj.shortName) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "No cloud PYQ papers uploaded yet. Tap '+' to add multi-year question papers, answer keys, and solutions.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(filtered, key = { it.documentId }) { paper ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${paper.examinationYear} • ${paper.subject.displayName} • ${paper.medium} Medium",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(paper.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                StatusPill(status = paper.publicationStatus)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (paper.pdfUrl.startsWith("https://")) {
                                    OutlinedButton(
                                        onClick = { onPreviewPdf(PdfPreviewSource.RemoteUrl(paper.pdfUrl, paper.title)) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Preview")
                                    }
                                }
                                if (paper.publicationStatus != PublicationStatus.PUBLISHED) {
                                    Button(
                                        onClick = { viewModel.updatePyqStatus(paper, PublicationStatus.PUBLISHED) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Filled.Publish, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Publish")
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { viewModel.updatePyqStatus(paper, PublicationStatus.DRAFT) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) { Text("Unpublish") }
                                }
                                Spacer(Modifier.weight(1f))
                                IconButton(onClick = { editingPaper = paper }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit PYQ")
                                }
                                IconButton(onClick = { pendingDelete = paper }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete PYQ", tint = MaterialTheme.colorScheme.error)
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
private fun PyqEditorDialog(
    existing: CloudPyqPaper?,
    uploadProgress: UploadProgressState,
    viewModel: AdminViewModel,
    onPreviewPdf: (PdfPreviewSource) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var subject by remember(existing) { mutableStateOf(existing?.subject ?: SubjectId.MATHEMATICS) }
    var yearText by remember(existing) { mutableStateOf((existing?.examinationYear ?: 2025).toString()) }
    var medium by remember(existing) { mutableStateOf(existing?.medium ?: "English") }
    var title by remember(existing) { mutableStateOf(existing?.title ?: "Karnataka SSLC Annual Exam Paper") }
    var pdfUrl by remember(existing) { mutableStateOf(existing?.pdfUrl.orEmpty()) }
    var answerKeyUrl by remember(existing) { mutableStateOf(existing?.answerKeyUrl.orEmpty()) }
    var solutionsText by remember(existing) { mutableStateOf(existing?.solutionsText.orEmpty()) }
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
                categoryFolder = "pyq_papers",
                subject = subject,
                documentKey = "pyq_${yearText.ifBlank { "2025" }}"
            ) { uploaded ->
                pdfUrl = uploaded.downloadUrl
                fileName = uploaded.fileName
                fileSizeBytes = uploaded.fileSizeBytes
                storagePath = uploaded.storagePath
            }
        }
    }

    val keyPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            viewModel.uploadPdfAndCallback(
                context = context,
                uri = uri,
                categoryFolder = "pyq_answer_keys",
                subject = subject,
                documentKey = "pyq_key_${yearText.ifBlank { "2025" }}"
            ) { uploaded ->
                answerKeyUrl = uploaded.downloadUrl
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Upload PYQ Paper" else "Edit PYQ Paper") },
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
                        FilterChip(selected = subject == subj, onClick = { subject = subj }, label = { Text(subj.shortName) })
                    }
                }

                Text("Medium", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CloudPyqPaper.ALLOWED_MEDIUMS.forEach { m ->
                        FilterChip(selected = medium == m, onClick = { medium = m }, label = { Text(m) })
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { yearText = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Exam Year") },
                        singleLine = true,
                        modifier = Modifier.width(110.dp)
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(200) },
                        label = { Text("Paper Title") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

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
                        Text(if (pdfUrl.isBlank()) "Upload PYQ PDF" else "Replace PDF")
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
                    label = { Text("Verified HTTPS PYQ PDF URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = answerKeyUrl,
                        onValueChange = { answerKeyUrl = it.trim() },
                        label = { Text("Answer Key HTTPS URL") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = { keyPicker.launch(arrayOf("application/pdf")) }, enabled = !uploadProgress.isUploading) {
                        Text("Upload")
                    }
                }

                OutlinedTextField(
                    value = solutionsText,
                    onValueChange = { solutionsText = it.take(15000) },
                    label = { Text("Step-by-Step Solutions & Marking Notes") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        viewModel.savePyqPaper(
                            existingDocId = existing?.documentId,
                            subject = subject,
                            examinationYear = yearText.toIntOrNull() ?: 2025,
                            medium = medium,
                            title = title,
                            pdfUrl = pdfUrl,
                            answerKeyUrl = answerKeyUrl,
                            solutionsText = solutionsText,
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
                        viewModel.savePyqPaper(
                            existingDocId = existing?.documentId,
                            subject = subject,
                            examinationYear = yearText.toIntOrNull() ?: 2025,
                            medium = medium,
                            title = title,
                            pdfUrl = pdfUrl,
                            answerKeyUrl = answerKeyUrl,
                            solutionsText = solutionsText,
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
