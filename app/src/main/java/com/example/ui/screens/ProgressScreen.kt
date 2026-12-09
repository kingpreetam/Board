package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SubjectId
import com.example.ui.AppUiState
import com.example.ui.DayActivityBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.accentColor
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.IncorrectRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(
    uiState: AppUiState,
    onPracticeWeakTopic: (SubjectId, String) -> Unit,
    onStartQuickPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("progress_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Student Progress Analytics",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Saved locally on your device • Tracks every chapter, MCQ & model test",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Top KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProgressKpiCard("Questions Attempted", "${uiState.totalQuestionsAttempted}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    ProgressKpiCard("Accuracy", "${uiState.overallAccuracyPercent}%", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProgressKpiCard("Correct Answers", "${uiState.totalCorrectAnswers}", CorrectGreen, Modifier.weight(1f))
                    ProgressKpiCard("Incorrect Answers", "${uiState.totalIncorrectAnswers}", IncorrectRed, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProgressKpiCard("Tests Completed", "${uiState.totalTestsCompleted}", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                    ProgressKpiCard("Study Streak", "${uiState.studyStreak} Days", Color(0xFFD97706), Modifier.weight(1f))
                }
            }
        }

        // Weekly Activity Chart
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "Weekly Study Activity",
                        subtitle = "Questions practiced over the last 7 days"
                    )
                    Spacer(Modifier.height(14.dp))
                    WeeklyBarChart(bars = uiState.weeklyActivity)
                }
            }
        }

        // Subject-wise Performance & Chapter Completion
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionHeader(
                        title = "Subject-wise Mastery",
                        subtitle = "Chapter completion & MCQ accuracy across all 6 subjects"
                    )
                    uiState.subjectSummaries.forEach { summary ->
                        val accent = summary.subjectId.accentColor()
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = summary.subjectId.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Ch ${summary.completedChapters}/${summary.totalChapters} • ${summary.accuracyPercent}% acc",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent
                                )
                            }
                            LinearProgressIndicator(
                                progress = { summary.completionFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = accent,
                                trackColor = accent.copy(alpha = 0.15f)
                            )
                        }
                    }
                }
            }
        }

        // Weak Topics & Improvement Suggestions
        item {
            SectionHeader(
                title = "Weak Topics & Suggestions",
                subtitle = "Topics below 75% accuracy appear automatically"
            )
        }
        if (uiState.weakTopics.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.TrendingUp,
                    title = if (uiState.totalQuestionsAttempted == 0) "Start Practicing to See Insights" else "Strong Performance Across Topics!",
                    description = if (uiState.totalQuestionsAttempted == 0)
                        "Attempt MCQ practice tests to identify weak topics and receive tailored Karnataka SSLC improvement suggestions."
                    else
                        "You currently have no topics under 75% accuracy. Keep taking full Model Papers to stay sharp!",
                    actionText = "Practice MCQs",
                    onAction = onStartQuickPractice
                )
            }
        } else {
            items(uiState.weakTopics, key = { "${it.subjectId.name}_${it.topic}" }) { insight ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, IncorrectRed.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${insight.subjectId.shortName} • ${insight.topic}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = IncorrectRed.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${insight.accuracyPercent}% acc",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IncorrectRed,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(insight.suggestion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onPracticeWeakTopic(insight.subjectId, insight.topic) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Practice ${insight.topic}")
                        }
                    }
                }
            }
        }

        // Recent Test History
        item {
            SectionHeader(
                title = "Completed Tests & Model Exams",
                subtitle = "${uiState.testHistory.size} saved attempt(s)"
            )
        }
        if (uiState.testHistory.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Insights,
                    title = "No Tests Completed Yet",
                    description = "Finish a Practice MCQ session or Timed Model Examination to log your score history here."
                )
            }
        } else {
            items(uiState.testHistory.take(10), key = { it.id }) { result ->
                val dateText = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(result.completedAt))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(result.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${result.marksObtained}/${result.maxMarks} Marks • ${result.correctCount} right, ${result.incorrectCount} wrong",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(dateText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "${result.percentage.toInt()}%",
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (result.percentage >= 60f) CorrectGreen else MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressKpiCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WeeklyBarChart(bars: List<DayActivityBar>) {
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val maxVal = (bars.maxOfOrNull { it.questionsCount } ?: 0).coerceAtLeast(5)

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            if (bars.isEmpty()) return@Canvas
            val slotW = size.width / bars.size
            val barW = (slotW * 0.48f).coerceAtMost(36f)
            bars.forEachIndexed { idx, item ->
                val x = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                val ratio = (item.questionsCount.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val barH = (size.height * ratio).coerceAtLeast(if (item.questionsCount > 0) 14f else 0f)
                if (barH > 0f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, size.height - barH),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            bars.forEach { bar ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${bar.questionsCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = bar.dayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
