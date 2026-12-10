package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudModelPaper
import com.example.data.model.McqQuestion
import com.example.data.model.ModelExamPaper
import com.example.data.model.SubjectId
import com.example.ui.components.MarksBadge
import com.example.ui.components.PdfPreviewSource
import com.example.ui.components.accentColor
import com.example.ui.components.icon
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.IncorrectRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ModelExamListScreen(
    papers: List<ModelExamPaper>,
    cloudModelPapers: List<CloudModelPaper> = emptyList(),
    isOnline: Boolean,
    onBack: () -> Unit,
    onSelectPaper: (ModelExamPaper) -> Unit,
    onOpenOfficialPaper: (ModelExamPaper) -> Unit,
    onPreviewPdf: (PdfPreviewSource) -> Unit = {}
) {
    var selectedSubjectName by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedSubject = selectedSubjectName?.let { runCatching { SubjectId.valueOf(it) }.getOrNull() }
    val filteredPapers = remember(papers, selectedSubject) {
        if (selectedSubject == null) papers else papers.filter { it.subjectId == selectedSubject }
    }
    val filteredCloudPapers = remember(cloudModelPapers, selectedSubject) {
        if (selectedSubject == null) cloudModelPapers else cloudModelPapers.filter { it.subject == selectedSubject }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("model_exam_list_screen")
    ) {
        TopAppBar(
            title = {
                Column {
                    Text("Model Question Papers", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${papers.size} Individual KSEAB 2026–27 Papers (4 Sets × 6 Subjects)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedSubject == null,
                        onClick = { selectedSubjectName = null },
                        label = { Text("All (${papers.size})") }
                    )
                    SubjectId.entries.forEach { subj ->
                        val count = papers.count { it.subjectId == subj }
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { selectedSubjectName = subj.name },
                            label = { Text("${subj.shortName} ($count)") }
                        )
                    }
                }
            }

            if (filteredCloudPapers.isNotEmpty()) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.CloudDone,
                            contentDescription = "Published Cloud Papers",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Latest Published Model Papers (${filteredCloudPapers.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                items(filteredCloudPapers, key = { "cloud_mp_${it.documentId}" }) { cp ->
                    val accent = cp.subject.accentColor()
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_cloud_model_paper_${cp.documentId}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(8.dp), color = accent.copy(alpha = 0.16f)) {
                                    Text(
                                        text = "Model Paper #${cp.paperNumber} • ${cp.academicYear}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(cp.subject.displayName, style = MaterialTheme.typography.labelMedium)
                            }
                            Text(cp.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (cp.description.isNotBlank()) {
                                Text(cp.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (cp.pdfUrl.startsWith("https://")) {
                                    Button(
                                        onClick = { onPreviewPdf(PdfPreviewSource.RemoteUrl(cp.pdfUrl, cp.title)) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Open PDF")
                                    }
                                }
                                if (cp.answerKeyUrl.startsWith("https://")) {
                                    OutlinedButton(
                                        onClick = { onPreviewPdf(PdfPreviewSource.RemoteUrl(cp.answerKeyUrl, "${cp.title} – Answer Key")) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Answer Key")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(filteredPapers, key = { it.id }) { paper ->
                val accent = paper.subjectId.accentColor()
                val maxMarks = paper.objectiveMcqIds.size * paper.marksPerMcq
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectPaper(paper) }
                        .testTag("model_paper_${paper.id}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(paper.subjectId.icon(), contentDescription = paper.subjectId.displayName, tint = accent)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = accent.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "Set ${paper.setNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = paper.subjectId.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(paper.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${paper.objectiveMcqIds.size} Objective Qs ($maxMarks Marks) • ${paper.durationMinutes} Mins",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = paper.blueprintSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onSelectPaper(paper) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_model_paper_${paper.id}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Start Timed Model Examination")
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { onOpenOfficialPaper(paper) },
                            enabled = isOnline,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("official_model_pdf_${paper.id}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (isOnline) "Official KSEAB PDF Portal"
                                else "Connect online for Official KSEAB PDF"
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelExamRunnerScreen(
    paper: ModelExamPaper,
    questions: List<McqQuestion>,
    onBack: () -> Unit,
    onExamCompleted: (
        correct: Int,
        incorrect: Int,
        marksObtained: Int,
        maxMarks: Int,
        durationSeconds: Int,
        activity: Activity?
    ) -> Unit
) {
    val activity = LocalContext.current as? Activity
    var attemptNonce by remember { mutableIntStateOf(0) }
    val totalDurationSec = paper.durationMinutes * 60
    var remainingSeconds by remember(paper.id, attemptNonce) { mutableIntStateOf(totalDurationSec) }
    val selectedAnswers = remember(paper.id, attemptNonce) { mutableStateMapOf<String, Int>() }
    var isSubmitted by remember(paper.id, attemptNonce) { mutableStateOf(false) }
    var showSubmitConfirm by remember { mutableStateOf(false) }

    fun submitExam() {
        if (isSubmitted) return
        isSubmitted = true
        val correct = questions.count { q -> selectedAnswers[q.id] == q.correctIndex }
        val incorrect = questions.count { q ->
            val ans = selectedAnswers[q.id]
            ans != null && ans != q.correctIndex
        }
        val marks = correct * paper.marksPerMcq
        val maxMarks = questions.size * paper.marksPerMcq
        val elapsed = (totalDurationSec - remainingSeconds).coerceAtLeast(1)
        onExamCompleted(correct, incorrect, marks, maxMarks, elapsed, activity)
    }

    LaunchedEffect(paper.id, attemptNonce, isSubmitted) {
        while (!isSubmitted && remainingSeconds > 0) {
            delay(1_000L)
            remainingSeconds--
        }
        if (!isSubmitted && remainingSeconds == 0) {
            submitExam()
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val timeLabel = "%02d:%02d".format(mins, secs)

    if (showSubmitConfirm) {
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text("Submit Model Examination?") },
            text = {
                Text("You have answered ${selectedAnswers.size} of ${questions.size} objective questions. Submit now to calculate your marks, percentage, and answer review?")
            },
            confirmButton = {
                Button(onClick = {
                    showSubmitConfirm = false
                    submitExam()
                }) {
                    Text("Submit Exam")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) {
                    Text("Continue Writing")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("model_exam_runner_screen")
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(paper.subjectId.displayName + " Model Exam", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (isSubmitted) "Exam Evaluated" else "${selectedAnswers.size}/${questions.size} Answered",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                if (!isSubmitted) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (remainingSeconds < 120) IncorrectRed.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Timer,
                                contentDescription = "Timer",
                                modifier = Modifier.size(16.dp),
                                tint = if (remainingSeconds < 120) IncorrectRed else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = timeLabel,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (remainingSeconds < 120) IncorrectRed else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        )

        if (isSubmitted) {
            val correctCount = questions.count { q -> selectedAnswers[q.id] == q.correctIndex }
            val maxMarks = questions.size * paper.marksPerMcq
            val marksObtained = correctCount * paper.marksPerMcq
            val percentage = if (maxMarks > 0) ((marksObtained * 100f) / maxMarks).toInt() else 0
            val gradeLabel = when {
                percentage >= 85 -> "Distinction (A+)"
                percentage >= 70 -> "First Class (A)"
                percentage >= 50 -> "Second Class (B)"
                percentage >= 35 -> "Pass Class (C)"
                else -> "Needs Focused Revision"
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$percentage%",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Marks: $marksObtained / $maxMarks • $gradeLabel",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(
                                    onClick = { attemptNonce++ },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("retake_model_exam_btn")
                                ) {
                                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Retake Exam")
                                }
                                OutlinedButton(onClick = onBack, shape = RoundedCornerShape(12.dp)) {
                                    Text("All Papers")
                                }
                            }
                        }
                    }
                }

                // Topic-wise Performance Analysis
                item {
                    val topicBreakdown = questions.groupBy { it.topic }.map { (topic, list) ->
                        val ok = list.count { selectedAnswers[it.id] == it.correctIndex }
                        Triple(topic, ok, list.size)
                    }
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Topic Performance Analysis", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            topicBreakdown.forEach { (topic, ok, tot) ->
                                val pct = if (tot > 0) (ok * 100) / tot else 0
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(topic, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    Text(
                                        "$ok/$tot ($pct%)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (pct >= 70) CorrectGreen else IncorrectRed
                                    )
                                }
                            }
                        }
                    }
                }

                // KSEAB Descriptive Blueprint Review
                item {
                    Text("Descriptive Section Self-Check (KSEAB Pattern)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(paper.descriptiveReviewItems) { item ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(item.sectionTitle, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                MarksBadge(marks = item.marks)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(item.question, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(6.dp))
                            Text("Key Marking Scheme: ${item.modelAnswerPoints}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                item {
                    Text("Objective Answer Key & Explanations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                itemsIndexed(questions, key = { _, q -> q.id }) { idx, q ->
                    val chosen = selectedAnswers[q.id]
                    val right = chosen == q.correctIndex
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (right) CorrectGreen.copy(alpha = 0.45f) else IncorrectRed.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Q${idx + 1}. ${q.question}", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Your answer: ${chosen?.let { q.options.getOrNull(it) } ?: "Skipped"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (right) CorrectGreen else IncorrectRed
                            )
                            Text(
                                "Correct: ${q.options[q.correctIndex]}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CorrectGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("Explanation: ${q.explanation}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(questions, key = { _, q -> q.id }) { idx, q ->
                    val selected = selectedAnswers[q.id]
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Question ${idx + 1}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                MarksBadge(marks = paper.marksPerMcq)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(q.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            q.options.forEachIndexed { optIdx, optText ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedAnswers[q.id] = optIdx }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selected == optIdx,
                                        onClick = { selectedAnswers[q.id] = optIdx }
                                    )
                                    Text(
                                        text = "${'A' + optIdx}. $optText",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(tonalElevation = 4.dp, color = MaterialTheme.colorScheme.surface) {
                Button(
                    onClick = { showSubmitConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .height(48.dp)
                        .testTag("submit_model_exam_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Submit Model Paper (${selectedAnswers.size}/${questions.size} Answered)")
                }
            }
        }
    }
}
