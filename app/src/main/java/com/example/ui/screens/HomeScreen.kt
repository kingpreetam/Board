package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChapterContent
import com.example.data.model.McqQuestion
import com.example.data.model.SubjectId
import com.example.ui.AppUiState
import com.example.ui.SubjectProgressSummary
import com.example.ui.components.InstagramDeveloperCard
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.accentColor
import com.example.ui.components.icon
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.IncorrectRed
import com.example.util.SoundFeedback

@Composable
fun HomeScreen(
    uiState: AppUiState,
    onSubjectClick: (SubjectId) -> Unit,
    onChapterClick: (ChapterContent) -> Unit,
    onOpenMcqPractice: () -> Unit,
    onOpenPyq: () -> Unit,
    onOpenModelPapers: () -> Unit,
    onOpenRevisionHub: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenReminders: () -> Unit,
    onDailyQuestionAnswered: (McqQuestion, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Branded Header
        item {
            HomeBrandHeader(
                studyStreak = uiState.studyStreak,
                onOpenReminders = onOpenReminders
            )
        }

        // Offline Banner when disconnected
        item {
            OfflineStatusBanner(isOnline = uiState.isOnline)
        }

        // Hero Welcome + Exam Countdown + Daily Goal Card
        item {
            HeroExamDashboardCard(
                daysToExam = uiState.daysToExam,
                todayDone = uiState.todayQuestionsDone,
                dailyTarget = uiState.settings.dailyQuestionTarget,
                studyStreak = uiState.studyStreak,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Student Progress Overview Row
        item {
            ProgressOverviewStrip(
                uiState = uiState,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Quick Study Tools Strip
        item {
            QuickToolsRow(
                onMcq = onOpenMcqPractice,
                onPyq = onOpenPyq,
                onModel = onOpenModelPapers,
                onRevision = onOpenRevisionHub,
                onBookmarks = onOpenBookmarks,
                onReminders = onOpenReminders
            )
        }

        // Six Subject Cards (2-column manual grid inside LazyColumn for buttery smooth scroll)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = "Class 10 SSLC Subjects",
                    subtitle = "Karnataka State Board (KSEAB) 2026–2027 Syllabus"
                )
                val rows = uiState.subjectSummaries.chunked(2)
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { summary ->
                            SubjectGridCard(
                                summary = summary,
                                onClick = { onSubjectClick(summary.subjectId) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Daily Practice Question Interactive Card
        uiState.dailyPracticeMcq?.let { dailyQ ->
            item {
                DailyPracticeQuestionCard(
                    question = dailyQ,
                    soundEnabled = uiState.settings.soundEnabled,
                    onAnswered = { selectedIdx -> onDailyQuestionAnswered(dailyQ, selectedIdx) },
                    onStartFullPractice = onOpenMcqPractice,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Recently Studied Chapters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Recently Studied Chapters",
                    subtitle = if (uiState.recentlyStudiedChapters.isEmpty())
                        "Open any subject chapter to start tracking your journey"
                    else
                        "Pick up right where you left off",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                if (uiState.recentlyStudiedChapters.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable { onSubjectClick(SubjectId.MATHEMATICS) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TipsAndUpdates,
                                contentDescription = "Start learning",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Start with Chapter 1: Real Numbers",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tap here to explore complete notes, formulas & important questions.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.recentlyStudiedChapters, key = { it.id }) { chapter ->
                            val accent = chapter.subjectId.accentColor()
                            val isDone = uiState.completedChapterIds.contains(chapter.id)
                            Card(
                                modifier = Modifier
                                    .width(220.dp)
                                    .clickable { onChapterClick(chapter) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = accent.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = chapter.subjectId.shortName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        if (isDone) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Completed",
                                                tint = CorrectGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "Ch ${chapter.chapterNumber}: ${chapter.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = chapter.unitGroup,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Developer Instagram Branding Card
        item {
            InstagramDeveloperCard(
                compact = true,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun HomeBrandHeader(
    studyStreak: Int,
    onOpenReminders: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 12.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_app_icon_fg_1796831717977),
            contentDescription = "Karnataka SSLC Master 2027 Logo",
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Karnataka SSLC Master 2027",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "KSEAB Class 10 • Academic Year 2026–27",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = "Study streak",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${studyStreak}d",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        IconButton(
            onClick = onOpenReminders,
            modifier = Modifier.testTag("home_reminders_button")
        ) {
            Icon(
                imageVector = Icons.Filled.NotificationsActive,
                contentDescription = "Study reminders",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun HeroExamDashboardCard(
    daysToExam: Int,
    todayDone: Int,
    dailyTarget: Int,
    studyStreak: Int,
    modifier: Modifier = Modifier
) {
    val progress = (todayDone.toFloat() / dailyTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_countdown_card"),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_study_banner_1796831717246),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xEE0F2248),
                                Color(0xCC1A3668),
                                Color(0x551A3668)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0x33FBBF24)
                    ) {
                        Text(
                            text = "SSLC 2027 COUNTDOWN",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "$daysToExam Days Left",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Welcome, Scholar! Stay consistent every day for distinction in 2027.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE2E8F0)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (studyStreak > 0) "$studyStreak-day study streak!" else "Start your streak today",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFFDE68A)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                // Daily Goal Ring
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xCC0D1B38),
                    border = BorderStroke(1.dp, Color(0x44FFFFFF))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.size(62.dp),
                                color = Color(0xFFFBBF24),
                                trackColor = Color(0x33FFFFFF),
                                strokeWidth = 6.dp,
                                strokeCap = StrokeCap.Round
                            )
                            Text(
                                text = "$todayDone/$dailyTarget",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Daily Goal",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressOverviewStrip(
    uiState: AppUiState,
    modifier: Modifier = Modifier
) {
    val totalChapters = uiState.subjectSummaries.sumOf { it.totalChapters }
    val doneChapters = uiState.completedChapterIds.size
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OverviewMetricCard(
            label = "Chapters",
            value = "$doneChapters/$totalChapters",
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        OverviewMetricCard(
            label = "MCQs Done",
            value = "${uiState.totalQuestionsAttempted}",
            accent = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f)
        )
        OverviewMetricCard(
            label = "Accuracy",
            value = "${uiState.overallAccuracyPercent}%",
            accent = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun OverviewMetricCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickToolsRow(
    onMcq: () -> Unit,
    onPyq: () -> Unit,
    onModel: () -> Unit,
    onRevision: () -> Unit,
    onBookmarks: () -> Unit,
    onReminders: () -> Unit
) {
    data class QuickAction(val title: String, val icon: ImageVector, val color: Color, val tag: String, val onClick: () -> Unit)
    val items = listOf(
        QuickAction("MCQ Practice", Icons.Filled.Quiz, Color(0xFF1D4ED8), "quick_mcq", onMcq),
        QuickAction("PYQ Papers", Icons.Filled.HistoryEdu, Color(0xFF0F766E), "quick_pyq", onPyq),
        QuickAction("Model Exams", Icons.Filled.Timer, Color(0xFFC2410C), "quick_model", onModel),
        QuickAction("Important Qs", Icons.Filled.Star, Color(0xFFB45309), "quick_important", onRevision),
        QuickAction("Bookmarks", Icons.Filled.Bookmark, Color(0xFFBE123C), "quick_bookmarks", onBookmarks),
        QuickAction("Reminders", Icons.Filled.Description, Color(0xFF7E22CE), "quick_reminders", onReminders)
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items, key = { it.tag }) { action ->
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = action.onClick)
                    .testTag(action.tag),
                shape = RoundedCornerShape(16.dp),
                color = action.color.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, action.color.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.title,
                        tint = action.color,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = action.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = action.color,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectGridCard(
    summary: SubjectProgressSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = summary.subjectId.accentColor()
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("subject_card_${summary.subjectId.name.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = summary.subjectId.icon(),
                        contentDescription = summary.subjectId.displayName,
                        tint = accent,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Text(
                    text = "${summary.completedChapters}/${summary.totalChapters}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = summary.subjectId.displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = summary.subjectId.boardTag,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { summary.completionFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accent,
                trackColor = accent.copy(alpha = 0.15f)
            )
        }
    }
}

@Composable
private fun DailyPracticeQuestionCard(
    question: McqQuestion,
    soundEnabled: Boolean,
    onAnswered: (Int) -> Unit,
    onStartFullPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedOption by rememberSaveable(question.id) { mutableIntStateOf(-1) }
    val isAnswered = selectedOption != -1

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_practice_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "DAILY PRACTICE QUESTION • ${question.subjectId.shortName.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = question.difficulty.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = question.question,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            question.options.forEachIndexed { idx, opt ->
                val isCorrectOpt = idx == question.correctIndex
                val isSelected = idx == selectedOption
                val borderColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                    isCorrectOpt -> CorrectGreen
                    isSelected -> IncorrectRed
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val bgColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.surfaceContainerLow
                    isCorrectOpt -> CorrectGreen.copy(alpha = 0.14f)
                    isSelected -> IncorrectRed.copy(alpha = 0.14f)
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !isAnswered) {
                            selectedOption = idx
                            if (idx == question.correctIndex) {
                                SoundFeedback.playCorrect(soundEnabled)
                            } else {
                                SoundFeedback.playIncorrect(soundEnabled)
                            }
                            onAnswered(idx)
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${('A' + idx)}.",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            AnimatedVisibility(visible = isAnswered) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = "Explanation: ${question.explanation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Practice more questions in the Practice tab →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable(onClick = onStartFullPractice)
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}
