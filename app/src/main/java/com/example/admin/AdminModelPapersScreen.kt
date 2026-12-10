package com.example.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.PictureAsPdf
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudModelPaper
import com.example.data.cloud.PdfFileUploader
import com.example.data.cloud.PublicationStatus
import com.example.data.model.SubjectId
import com.example.ui.components.PdfPreviewSource

@Composable
fun AdminModelPapersScreen(
    uiState: AdminConsoleUiState,
    viewModel: AdminViewModel,
    onPreviewPdf: (PdfPreviewSource) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubjectFilter by remember { mutableStateOf<SubjectId?>(null) }
    var editingPaper by remember { mutableStateOf<CloudModelPaper?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var defaultSlotNumber by remember { mutableIntStateOf(1) }
    var paperPendingDelete by remember { mutableStateOf<CloudModelPaper?>(null) }

    val filteredPapers = remember(uiState.modelPapers, selectedSubjectFilter) {
        uiState.modelPapers.filter { selectedSubjectFilter == null || it.subject == selectedSubjectFilter }
            .sortedBy { it.paperNumber }
    }
    val existingBySlot = remember(uiState.modelPapers) {
        uiState.modelPapers.associateBy { it.paperNumber }
    }

    if (paperPendingDelete != null) {
        val target = paperPendingDelete!!
        AlertDialog(
            onDismissRequest = { paperPendingDelete = null },
            title = { Text("Delete Model Paper #${target.paperNumber}?") },
            text = { Text("This will permanently remove '${target.title}' from the cloud database and student sync.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteModelPaper(target)
                        paperPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { paperPendingDelete = null }) { Text("Cancel") } }
        )
    }

    if (showCreateDialog || editingPaper != null) {
        ModelPaperEditorDialog(
            existing = editingPaper,
            initialPaperNumber = editingPaper?.paperNumber ?: defaultSlotNumber,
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
            .testTag("admin_model_papers_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val nextOpen = (1..24).firstOrNull { !existingBySlot.containsKey(it) } ?: 1
                    defaultSlotNumber = nextOpen
                    editingPaper = null
                    showCreateDialog = true
                },
                modifier = Modifier.testTag("admin_add_model_paper_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Model Question Paper")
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
                Text(
                    text = "Model Question Papers (1–24)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap any slot 1–24 to upload or edit. Only Published papers with verified PDFs appear to students.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 24-Slot Status Matrix Strip
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "24-Paper Collection Tracker (${uiState.modelPapers.size}/24 configured)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (1..24).forEach { slot ->
                                val paper = existingBySlot[slot]
                                val bg = when (paper?.publicationStatus) {
                                    PublicationStatus.PUBLISHED -> Color(0xFFDCFCE7)
                                    PublicationStatus.DRAFT -> Color(0xFFFEF3C7)
                                    PublicationStatus.ARCHIVED -> Color(0xFFE5E7EB)
                                    null -> MaterialTheme.colorScheme.surfaceVariant
                                }
                                val fg = when (paper?.publicationStatus) {
                                    PublicationStatus.PUBLISHED -> Color(0xFF166534)
                                    PublicationStatus.DRAFT -> Color(0xFF92400E)
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = bg,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clickable {
                                            if (paper != null) {
                                                editingPaper = paper
                                            } else {
                                                defaultSlotNumber = slot
                                                showCreateDialog = true
                                            }
                                        }
                                        .testTag("model_paper_slot_$slot")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "$slot",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = fg
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Subject Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedSubjectFilter == null,
                        onClick = { selectedSubjectFilter = null },
                        label = { Text("All (${uiState.modelPapers.size})") }
                    )
                    SubjectId.entries.forEach { subj ->
                        FilterChip(
                            selected = selectedSubjectFilter == subj,
                            onClick = { selectedSubjectFilter = subj },
                            label = { Text(subj.shortName) }
                        )
                    }
                }
            }

            if (filteredPapers.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "No cloud Model Question Papers in this filter yet. Tap '+' or any numbered slot above to upload PDF Model Papers 1–24.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(filteredPapers, key = { it.documentId }) { paper ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "#${paper.paperNumber}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(paper.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = "${paper.subject.displayName} • ${paper.academicYear} • ${if (paper.fileSizeBytes > 0) PdfFileUploader.formatFileSize(paper.fileSizeBytes) else if (paper.pdfUrl.startsWith("https://")) "HTTPS PDF" else "No PDF yet"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(status = paper.publicationStatus)
                            }

                            if (paper.description.isNotBlank()) {
                                Text(paper.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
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
                                        onClick = { viewModel.updateModelPaperStatus(paper, PublicationStatus.PUBLISHED) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Filled.Publish, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Publish")
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { viewModel.updateModelPaperStatus(paper, PublicationStatus.DRAFT) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text("Unpublish")
                                    }
                                }
                                Spacer(Modifier.weight(1f))
                                IconButton(onClick = { editingPaper = paper }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit model paper")
                                }
                                IconButton(onClick = { paperPendingDelete = paper }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete model paper", tint = MaterialTheme.colorScheme.error)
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
private fun ModelPaperEditorDialog(
    existing: CloudModelPaper?,
    initialPaperNumber: Int,
    uploadProgress: UploadProgressState,
    viewModel: AdminViewModel,
    onPreviewPdf: (PdfPreviewSource) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var paperNumberText by remember(existing, initialPaperNumber) { mutableStateOf(initialPaperNumber.toString()) }
    var selectedSubject by remember(existing) { mutableStateOf(existing?.subject ?: SubjectId.MATHEMATICS) }
    var title by remember(existing, initialPaperNumber) {
        mutableStateOf(existing?.title ?: "Karnataka SSLC ${SubjectId.MATHEMATICS.displayName} Model Paper $initialPaperNumber")
    }
    var academicYear by remember(existing) { mutableStateOf(existing?.academicYear ?: "2026-2027") }
    var description by remember(existing) { mutableStateOf(existing?.description.orEmpty()) }
    var pdfUrl by remember(existing) { mutableStateOf(existing?.pdfUrl.orEmpty()) }
    var answerKeyUrl by remember(existing) { mutableStateOf(existing?.answerKeyUrl.orEmpty()) }
    var fileName by remember(existing) { mutableStateOf(existing?.fileName.orEmpty()) }
    var fileSizeBytes by remember(existing) { mutableLongStateOf(existing?.fileSizeBytes ?: 0L) }
    var storagePath by remember(existing) { mutableStateOf(existing?.storagePath.orEmpty()) }
    var pickedLocalUri by remember { mutableStateOf<Uri?>(null) }

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pickedLocalUri = uri
            val num = paperNumberText.toIntOrNull()?.coerceIn(1, 24) ?: initialPaperNumber
            viewModel.uploadPdfAndCallback(
                context = context,
                uri = uri,
                categoryFolder = "model_papers",
                subject = selectedSubject,
                documentKey = "model_paper_$num"
            ) { uploaded ->
                pdfUrl = uploaded.downloadUrl
                fileName = uploaded.fileName
                fileSizeBytes = uploaded.fileSizeBytes
                storagePath = uploaded.storagePath
            }
        }
    }

    val answerKeyPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val num = paperNumberText.toIntOrNull()?.coerceIn(1, 24) ?: initialPaperNumber
            viewModel.uploadPdfAndCallback(
                context = context,
                uri = uri,
                categoryFolder = "model_papers_keys",
                subject = selectedSubject,
                documentKey = "model_key_$num"
            ) { uploaded ->
                answerKeyUrl = uploaded.downloadUrl
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Upload Model Question Paper" else "Edit Model Paper #${existing.paperNumber}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Select Subject", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SubjectId.entries.forEach { subj ->
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { selectedSubject = subj },
                            label = { Text(subj.shortName) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = paperNumberText,
                        onValueChange = { paperNumberText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Paper # (1–24)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = academicYear,
                        onValueChange = { academicYear = it.take(20) },
                        label = { Text("Academic Year") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(160) },
                    label = { Text("Paper Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(2000) },
                    label = { Text("Description / Blueprint Notes") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                // PDF Upload & Preview Section
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (fileName.isNotBlank()) "$fileName (${PdfFileUploader.formatFileSize(fileSizeBytes)})" else "Question Paper PDF",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                                Text(if (pdfUrl.isBlank()) "Pick PDF" else "Replace PDF")
                            }
                            if (pickedLocalUri != null || pdfUrl.startsWith("https://")) {
                                OutlinedButton(
                                    onClick = {
                                        val src = if (pickedLocalUri != null) {
                                            PdfPreviewSource.LocalUri(pickedLocalUri!!, title)
                                        } else {
                                            PdfPreviewSource.RemoteUrl(pdfUrl, title)
                                        }
                                        onPreviewPdf(src)
                                    }
                                ) {
                                    Text("Preview")
                                }
                            }
                        }
                        OutlinedTextField(
                            value = pdfUrl,
                            onValueChange = { pdfUrl = it.trim() },
                            label = { Text("Verified HTTPS PDF URL") },
                            placeholder = { Text("https://...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Answer Key PDF / URL
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = answerKeyUrl,
                        onValueChange = { answerKeyUrl = it.trim() },
                        label = { Text("Answer Key HTTPS URL (Optional)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { answerKeyPicker.launch(arrayOf("application/pdf")) },
                        enabled = !uploadProgress.isUploading
                    ) { Text("Upload") }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        viewModel.saveModelPaper(
                            existingDocId = existing?.documentId,
                            paperNumber = paperNumberText.toIntOrNull() ?: initialPaperNumber,
                            subject = selectedSubject,
                            title = title,
                            academicYear = academicYear,
                            pdfUrl = pdfUrl,
                            answerKeyUrl = answerKeyUrl,
                            description = description,
                            fileName = fileName,
                            fileSizeBytes = fileSizeBytes,
                            storagePath = storagePath,
                            status = PublicationStatus.DRAFT,
                            onSaved = onDismiss
                        )
                    },
                    enabled = !uploadProgress.isUploading
                ) { Text("Save Draft") }
                Button(
                    onClick = {
                        viewModel.saveModelPaper(
                            existingDocId = existing?.documentId,
                            paperNumber = paperNumberText.toIntOrNull() ?: initialPaperNumber,
                            subject = selectedSubject,
                            title = title,
                            academicYear = academicYear,
                            pdfUrl = pdfUrl,
                            answerKeyUrl = answerKeyUrl,
                            description = description,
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
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
