package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudPyqPaper
import com.example.data.local.BookmarkEntity
import com.example.data.model.ChapterContent
import com.example.data.model.DiagramStudyGuide
import com.example.data.model.McqQuestion
import com.example.data.model.PyqPaperMeta
import com.example.data.model.SubjectId
import com.example.data.model.SubjectiveQuestion
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExamDiagramCanvas
import com.example.ui.components.MarksBadge
import com.example.ui.components.PdfPreviewSource
import com.example.ui.components.accentColor
import com.example.util.ExternalIntents

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PyqScreen(
    papers: List<PyqPaperMeta>,
    cloudPyqPapers: List<CloudPyqPaper> = emptyList(),
    isOnline: Boolean,
    onBack: () -> Unit,
    onOpenPaper: (PyqPaperMeta) -> Unit,
    onPreviewPdf: (PdfPreviewSource) -> Unit = {}
) {
    val context = LocalContext.current
    val years = remember(papers, cloudPyqPapers) {
        (papers.map { it.year } + cloudPyqPapers.map { it.examinationYear }).distinct().sortedDescending()
    }
    var selectedYear by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedSubjectName by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedSubject = selectedSubjectName?.let { runCatching { SubjectId.valueOf(it) }.getOrNull() }

    val filtered = remember(papers, selectedYear, selectedSubject) {
        papers.filter { p ->
            (selectedYear == null || p.year == selectedYear) &&
                (selectedSubject == null || p.subjectId == selectedSubject)
        }
    }
    val filteredCloud = remember(cloudPyqPapers, selectedYear, selectedSubject) {
        cloudPyqPapers.filter { p ->
            (selectedYear == null || p.examinationYear == selectedYear) &&
                (selectedSubject == null || p.subject == selectedSubject)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("pyq_screen")
    ) {
        TopAppBar(
            title = {
                Column {
                    Text("Previous Year Questions (PYQ)", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${papers.size} Papers • All 6 Subjects (2023–2025)",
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
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Authentic Year Attribution & Official KSEAB Downloads",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Select any subject and year below to open the solved previous-year paper with step-by-step solutions and official KSEAB PDF reference.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { ExternalIntents.openWebUrl(context, ExternalIntents.KSEAB_OFFICIAL_URL) },
                            enabled = isOnline,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isOnline) "Open Official KSEAB Portal (kseab.karnataka.gov.in)" else "Connect online to open KSEAB PDFs")
                        }
                    }
                }
            }

            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedYear == null,
                        onClick = { selectedYear = null },
                        label = { Text("All Years") }
                    )
                    years.forEach { yr ->
                        FilterChip(
                            selected = selectedYear == yr,
                            onClick = { selectedYear = yr },
                            label = { Text("$yr") }
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedSubject == null,
                        onClick = { selectedSubjectName = null },
                        label = { Text("All Subjects") }
                    )
                    SubjectId.entries.forEach { subj ->
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { selectedSubjectName = subj.name },
                            label = { Text(subj.shortName) }
                        )
                    }
                }
            }

            if (filteredCloud.isNotEmpty()) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Latest Published PYQ Papers (${filteredCloud.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                items(filteredCloud, key = { "cloud_pyq_${it.documentId}" }) { cp ->
                    val accent = cp.subject.accentColor()
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(8.dp), color = accent.copy(alpha = 0.14f)) {
                                Text(
                                    text = "${cp.examinationYear} • ${cp.subject.displayName} • ${cp.medium} Medium",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(cp.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (cp.solutionsText.isNotBlank()) {
                                Text(cp.solutionsText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                    ) { Text("Answer Key") }
                                }
                            }
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { paper ->
                val accent = paper.subjectId.accentColor()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPaper(paper) }
                        .testTag("pyq_card_${paper.id}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accent.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${paper.year} • ${paper.subjectId.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "${paper.maxMarks} Marks • ${paper.items.size} Solved Qs",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(paper.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${paper.examSession} • ${paper.sourceAttribution}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onOpenPaper(paper) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_pyq_${paper.id}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open PYQ Paper & Solutions")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RevisionHubScreen(
    allChapters: List<ChapterContent>,
    allQuestions: List<SubjectiveQuestion>,
    diagrams: List<DiagramStudyGuide>,
    bookmarkedIds: Set<String>,
    onBack: () -> Unit,
    onBookmarkQuestion: (id: String, subject: SubjectId, title: String, subtitle: String, answer: String) -> Unit
) {
    val tabs = listOf("Important Qs", "Formulas & Grammar", "Definitions", "Diagrams")
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedMarks by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedSubjectName by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedSubject = selectedSubjectName?.let { runCatching { SubjectId.valueOf(it) }.getOrNull() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("revision_hub_screen")
    ) {
        TopAppBar(
            title = {
                Column {
                    Text("Important Qs & Revision", style = MaterialTheme.typography.titleLarge)
                    Text("1/2/3/4-Mark Questions, Formulas, Definitions & Diagrams", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )

        PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 16.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(label) })
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = "Note: Organized by KSEAB marks weightage (1M, 2M, 3M, 4M) and frequently tested concepts. Appearance in the official board exam is never guaranteed.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = selectedMarks == null, onClick = { selectedMarks = null }, label = { Text("All Marks") })
                            listOf(1, 2, 3, 4).forEach { m ->
                                FilterChip(
                                    selected = selectedMarks == m,
                                    onClick = { selectedMarks = m },
                                    label = { Text("$m Mark${if (m > 1) "s" else ""}") }
                                )
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = selectedSubject == null, onClick = { selectedSubjectName = null }, label = { Text("All") })
                            SubjectId.entries.forEach { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = { selectedSubjectName = subj.name },
                                    label = { Text(subj.shortName) }
                                )
                            }
                        }
                    }
                    val filteredQs = allQuestions.filter { q ->
                        (selectedMarks == null || q.marks == selectedMarks) &&
                            (selectedSubject == null || q.subjectId == selectedSubject)
                    }
                    items(filteredQs, key = { it.id }) { q ->
                        val saved = bookmarkedIds.contains(q.id)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        MarksBadge(marks = q.marks)
                                        Text(q.subjectId.shortName, style = MaterialTheme.typography.labelMedium, color = q.subjectId.accentColor())
                                    }
                                    IconButton(
                                        onClick = {
                                            onBookmarkQuestion(q.id, q.subjectId, q.question, "${q.subjectId.displayName} • ${q.marks}M", q.answer)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                            contentDescription = "Bookmark",
                                            tint = if (saved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(q.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(6.dp))
                                Text(q.answer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                1 -> {
                    items(allChapters, key = { "form_${it.id}" }) { ch ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${ch.subjectId.shortName} • ${ch.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ch.subjectId.accentColor(),
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                ch.formulasOrGrammar.forEach { item ->
                                    Text("• $item", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                                }
                            }
                        }
                    }
                }

                2 -> {
                    items(allChapters.filter { it.definitions.isNotEmpty() }, key = { "def_${it.id}" }) { ch ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${ch.subjectId.shortName} • ${ch.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ch.subjectId.accentColor(),
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                ch.definitions.forEach { d ->
                                    Text(d.term, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(d.definition, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 6.dp))
                                }
                            }
                        }
                    }
                }

                else -> {
                    items(diagrams, key = { it.id }) { diag ->
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "${diag.subjectId.displayName} Diagram",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = diag.subjectId.accentColor()
                                )
                                Text(diag.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(10.dp))
                                ExamDiagramCanvas(diagramType = diag.diagramType)
                                Spacer(Modifier.height(10.dp))
                                Text(diag.summary, style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(8.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    diag.labels.forEach { label ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
    bookmarks: List<BookmarkEntity>,
    incorrectQuestions: List<McqQuestion>,
    onBack: () -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onPracticeBookmarkedMcqs: () -> Unit,
    onRetryIncorrectMcqs: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val savedMcqCount = bookmarks.count { it.itemType == "MCQ" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("bookmarks_screen")
    ) {
        TopAppBar(
            title = { Text("Bookmarks & Wrong Answers") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )

        PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 16.dp) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Saved (${bookmarks.size})") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Wrong Answers (${incorrectQuestions.size})") })
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedTab == 0) {
                if (savedMcqCount > 0) {
                    item {
                        Button(
                            onClick = onPracticeBookmarkedMcqs,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("practice_bookmarked_mcqs_btn"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Practice Bookmarked MCQs ($savedMcqCount)")
                        }
                    }
                }

                if (bookmarks.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Bookmark,
                            title = "No Bookmarks Saved Yet",
                            description = "Tap the bookmark icon on any chapter, MCQ, PYQ, or important question to build your quick revision list."
                        )
                    }
                } else {
                    items(bookmarks, key = { it.itemId }) { bm ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${bm.itemType} • ${bm.subtitle}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onRemoveBookmark(bm.itemId) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Remove bookmark", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                Text(bm.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(6.dp))
                                Text(bm.answerPreview, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            } else {
                if (incorrectQuestions.isNotEmpty()) {
                    item {
                        Button(
                            onClick = onRetryIncorrectMcqs,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("retry_wrong_answers_btn"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Retry All Incorrect Questions (${incorrectQuestions.size})")
                        }
                    }
                }

                if (incorrectQuestions.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Replay,
                            title = "Zero Incorrect Questions!",
                            description = "Questions you miss during MCQ practice will automatically appear here for targeted review and retry."
                        )
                    }
                } else {
                    items(incorrectQuestions, key = { it.id }) { q ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("${q.subjectId.displayName} • ${q.topic}", style = MaterialTheme.typography.labelSmall, color = q.subjectId.accentColor())
                                Spacer(Modifier.height(4.dp))
                                Text(q.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(6.dp))
                                Text("Correct Answer: ${q.options[q.correctIndex]}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
