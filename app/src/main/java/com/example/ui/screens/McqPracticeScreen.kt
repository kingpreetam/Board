package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.McqQuestion
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.IncorrectRed
import com.example.ui.theme.ReviewAmber
import com.example.util.SoundFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun McqPracticeScreen(
    sessionTitle: String,
    questions: List<McqQuestion>,
    bookmarkedIds: Set<String>,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onAnswerRecorded: (McqQuestion, Int) -> Unit,
    onToggleBookmark: (McqQuestion) -> Unit,
    onSessionFinished: (
        total: Int,
        correct: Int,
        incorrect: Int,
        durationSeconds: Int,
        activity: Activity?
    ) -> Unit
) {
    val activity = LocalContext.current as? Activity
    var activeQuestions by remember(questions) { mutableStateOf(questions) }
    var currentIndex by remember(activeQuestions) { mutableIntStateOf(0) }
    val selectedAnswers = remember(activeQuestions) { mutableStateMapOf<String, Int>() }
    val reviewFlags = remember(activeQuestions) { mutableStateMapOf<String, Boolean>() }
    var showResults by remember(activeQuestions) { mutableStateOf(false) }
    val startedAtMs = remember(activeQuestions) { System.currentTimeMillis() }

    if (activeQuestions.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(sessionTitle) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
            Box(modifier = Modifier.padding(16.dp)) {
                EmptyStateCard(
                    icon = Icons.Filled.Quiz,
                    title = "No matching questions found",
                    description = "Try broadening your subject, topic, or difficulty filters to start practicing.",
                    actionText = "Go Back",
                    onAction = onBack
                )
            }
        }
        return
    }

    if (showResults) {
        val correctCount = activeQuestions.count { q -> selectedAnswers[q.id] == q.correctIndex }
        val answeredCount = selectedAnswers.size
        val incorrectQuestions = activeQuestions.filter { q ->
            val ans = selectedAnswers[q.id]
            ans != null && ans != q.correctIndex
        }
        val accuracy = if (activeQuestions.isNotEmpty()) ((correctCount * 100f) / activeQuestions.size).toInt() else 0

        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("mcq_result_screen")
        ) {
            TopAppBar(
                title = { Text("Practice Result") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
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
                                text = "$accuracy%",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Score: $correctCount / ${activeQuestions.size} Correct",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Text("Answered: $answeredCount", style = MaterialTheme.typography.labelLarge)
                                Text("Correct: $correctCount", style = MaterialTheme.typography.labelLarge, color = CorrectGreen)
                                Text("Wrong: ${incorrectQuestions.size}", style = MaterialTheme.typography.labelLarge, color = IncorrectRed)
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (incorrectQuestions.isNotEmpty()) {
                            Button(
                                onClick = {
                                    activeQuestions = incorrectQuestions
                                    currentIndex = 0
                                    selectedAnswers.clear()
                                    reviewFlags.clear()
                                    showResults = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("retry_incorrect_btn"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Retry Wrong (${incorrectQuestions.size})")
                            }
                        }
                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Done")
                        }
                    }
                }

                item {
                    Text("Detailed Answer Review", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                itemsIndexed(activeQuestions, key = { _, q -> q.id }) { idx, q ->
                    val chosen = selectedAnswers[q.id]
                    val isRight = chosen == q.correctIndex
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (isRight) CorrectGreen.copy(alpha = 0.4f) else IncorrectRed.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Q${idx + 1}. ${q.question}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Your answer: ${chosen?.let { q.options.getOrNull(it) } ?: "Not attempted"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isRight) CorrectGreen else IncorrectRed
                            )
                            Text(
                                text = "Correct answer: ${q.options[q.correctIndex]}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CorrectGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Explanation: ${q.explanation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val currentQ = activeQuestions[currentIndex.coerceIn(0, activeQuestions.lastIndex)]
    val chosenIdx = selectedAnswers[currentQ.id]
    val isAnswered = chosenIdx != null
    val isBookmarked = bookmarkedIds.contains(currentQ.id)
    val isFlagged = reviewFlags[currentQ.id] == true
    val liveScore = activeQuestions.count { q -> selectedAnswers[q.id] == q.correctIndex }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mcq_practice_screen")
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(sessionTitle, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(
                        "Question ${currentIndex + 1} of ${activeQuestions.size} • Score: $liveScore",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("mcq_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(
                    onClick = { reviewFlags[currentQ.id] = !isFlagged },
                    modifier = Modifier.testTag("mcq_flag_review_btn")
                ) {
                    Icon(
                        imageVector = if (isFlagged) Icons.Filled.Flag else Icons.Filled.OutlinedFlag,
                        contentDescription = "Mark for review",
                        tint = if (isFlagged) ReviewAmber else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { onToggleBookmark(currentQ) },
                    modifier = Modifier.testTag("mcq_bookmark_btn")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Bookmark question",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / activeQuestions.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
        )

        // Question Palette Navigator
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(activeQuestions) { idx, q ->
                val ans = selectedAnswers[q.id]
                val flagged = reviewFlags[q.id] == true
                val bgColor = when {
                    idx == currentIndex -> MaterialTheme.colorScheme.primary
                    flagged -> ReviewAmber
                    ans == null -> MaterialTheme.colorScheme.surfaceVariant
                    ans == q.correctIndex -> CorrectGreen
                    else -> IncorrectRed
                }
                val textColor = if (ans == null && idx != currentIndex && !flagged)
                    MaterialTheme.colorScheme.onSurfaceVariant else Color.White

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(bgColor)
                        .clickable { currentIndex = idx },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${idx + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = textColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${currentQ.subjectId.shortName} • ${currentQ.topic}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = currentQ.difficulty.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    currentQ.pyqYear?.let { yr ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "PYQ $yr",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = currentQ.question,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            itemsIndexed(currentQ.options) { idx, optionText ->
                val isCorrectOpt = idx == currentQ.correctIndex
                val isSelected = idx == chosenIdx
                val borderColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                    isCorrectOpt -> CorrectGreen
                    isSelected -> IncorrectRed
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val bgColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.surface
                    isCorrectOpt -> CorrectGreen.copy(alpha = 0.14f)
                    isSelected -> IncorrectRed.copy(alpha = 0.14f)
                    else -> MaterialTheme.colorScheme.surface
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !isAnswered) {
                            selectedAnswers[currentQ.id] = idx
                            if (idx == currentQ.correctIndex) {
                                SoundFeedback.playCorrect(soundEnabled)
                            } else {
                                SoundFeedback.playIncorrect(soundEnabled)
                            }
                            onAnswerRecorded(currentQ, idx)
                        }
                        .testTag("mcq_option_$idx"),
                    shape = RoundedCornerShape(16.dp),
                    color = bgColor,
                    border = BorderStroke(1.5.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isAnswered && isCorrectOpt -> CorrectGreen
                                        isAnswered && isSelected -> IncorrectRed
                                        else -> MaterialTheme.colorScheme.primaryContainer
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${'A' + idx}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isAnswered && (isCorrectOpt || isSelected)) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (isAnswered && isCorrectOpt) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = CorrectGreen)
                        } else if (isAnswered && isSelected) {
                            Icon(Icons.Filled.Cancel, contentDescription = "Incorrect", tint = IncorrectRed)
                        }
                    }
                }
            }

            item {
                AnimatedVisibility(visible = isAnswered) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.testTag("mcq_explanation_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (chosenIdx == currentQ.correctIndex) "Correct! Well done." else "Not quite — Review Explanation:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (chosenIdx == currentQ.correctIndex) CorrectGreen else IncorrectRed
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = currentQ.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }
        }

        // Bottom Navigation Controls (Never overlaps ads; zero ads during questions!)
        Surface(tonalElevation = 4.dp, color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { if (currentIndex > 0) currentIndex-- },
                    enabled = currentIndex > 0,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Previous")
                }

                if (currentIndex < activeQuestions.lastIndex) {
                    Button(
                        onClick = { currentIndex++ },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("mcq_next_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Next")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                } else {
                    Button(
                        onClick = {
                            val correct = activeQuestions.count { q -> selectedAnswers[q.id] == q.correctIndex }
                            val incorrect = activeQuestions.count { q ->
                                val ans = selectedAnswers[q.id]
                                ans != null && ans != q.correctIndex
                            }
                            val durationSec = ((System.currentTimeMillis() - startedAtMs) / 1000L).toInt().coerceAtLeast(1)
                            showResults = true
                            onSessionFinished(activeQuestions.size, correct, incorrect, durationSec, activity)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("mcq_finish_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Finish & Score")
                    }
                }
            }
        }
    }
}
