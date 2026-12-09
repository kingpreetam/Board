package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DifficultyLevel
import com.example.data.model.SubjectId
import com.example.ui.AppUiState
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.components.SectionHeader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeHubScreen(
    uiState: AppUiState,
    topicsProvider: (SubjectId?) -> List<String>,
    bonusExamTips: List<Pair<String, String>>,
    onStartMcqSession: (subject: SubjectId?, topic: String?, difficulty: DifficultyLevel?, random: Boolean) -> Unit,
    onPracticeBookmarked: () -> Unit,
    onRetryIncorrect: () -> Unit,
    onOpenPyq: () -> Unit,
    onOpenModelPapers: () -> Unit,
    onOpenRevisionHub: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onWatchOptionalRewardedAd: (Activity?) -> Unit,
    modifier: Modifier = Modifier
) {
    val activity = LocalContext.current as? Activity
    var selectedSubjectName by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedDifficultyName by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedTopic by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedSubject = selectedSubjectName?.let { runCatching { SubjectId.valueOf(it) }.getOrNull() }
    val selectedDifficulty = selectedDifficultyName?.let { runCatching { DifficultyLevel.valueOf(it) }.getOrNull() }
    val availableTopics = topicsProvider(selectedSubject)
    val bookmarkedMcqCount = uiState.bookmarks.count { it.itemType == "MCQ" }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("practice_hub_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Exam Practice Studio",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "MCQs, Previous Year Papers, Timed Model Exams & Quick Revision",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            OfflineStatusBanner(isOnline = uiState.isOnline)
        }

        // Hero Banner Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(138.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_exam_trophy_banner_1796831719441),
                        contentDescription = "Exam practice studio",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xE60F1E3D), Color(0xBB1A3668), Color(0x551A3668))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "SSLC 2027 Examination Arena",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "72+ curated MCQs • Year-wise PYQs • Timed Model Papers",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE2E8F0)
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onStartMcqSession(null, null, null, true) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("random_mcq_practice_btn")
                        ) {
                            Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Quick Random 15-MCQ Mix")
                        }
                    }
                }
            }
        }

        // Core Exam Modules 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PracticeFeatureTile(
                        title = "PYQ Archive",
                        subtitle = "2023–2025 Papers & Keys",
                        icon = Icons.Filled.HistoryEdu,
                        accent = Color(0xFF0F766E),
                        testTag = "tile_pyq_archive",
                        onClick = onOpenPyq,
                        modifier = Modifier.weight(1f)
                    )
                    PracticeFeatureTile(
                        title = "Model Papers",
                        subtitle = "Timed KSEAB Exams",
                        icon = Icons.Filled.Timer,
                        accent = Color(0xFFC2410C),
                        testTag = "tile_model_papers",
                        onClick = onOpenModelPapers,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PracticeFeatureTile(
                        title = "Important Qs",
                        subtitle = "1M/2M/3M/4M & Diagrams",
                        icon = Icons.Filled.Star,
                        accent = Color(0xFFB45309),
                        testTag = "tile_important_qs",
                        onClick = onOpenRevisionHub,
                        modifier = Modifier.weight(1f)
                    )
                    PracticeFeatureTile(
                        title = "Bookmarks",
                        subtitle = "${uiState.bookmarks.size} Saved • ${uiState.incorrectMcqIds.size} Wrong",
                        icon = Icons.Filled.Bookmark,
                        accent = Color(0xFFBE123C),
                        testTag = "tile_bookmarks",
                        onClick = onOpenBookmarks,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Custom MCQ Practice Builder
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = "Custom MCQ Practice",
                        subtitle = "Filter by Subject, Topic, and Difficulty"
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Subject", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        FilterChip(
                            selected = selectedSubject == null,
                            onClick = {
                                selectedSubjectName = null
                                selectedTopic = null
                            },
                            label = { Text("All") }
                        )
                        SubjectId.entries.forEach { subj ->
                            FilterChip(
                                selected = selectedSubject == subj,
                                onClick = {
                                    selectedSubjectName = subj.name
                                    selectedTopic = null
                                },
                                label = { Text(subj.shortName) }
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text("Difficulty Level", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        FilterChip(
                            selected = selectedDifficulty == null,
                            onClick = { selectedDifficultyName = null },
                            label = { Text("All Levels") }
                        )
                        DifficultyLevel.entries.forEach { diff ->
                            FilterChip(
                                selected = selectedDifficulty == diff,
                                onClick = { selectedDifficultyName = diff.name },
                                label = { Text(diff.label) }
                            )
                        }
                    }

                    if (selectedSubject != null && availableTopics.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text("Topic (Optional)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            FilterChip(
                                selected = selectedTopic == null,
                                onClick = { selectedTopic = null },
                                label = { Text("All Topics") }
                            )
                            availableTopics.take(8).forEach { topic ->
                                FilterChip(
                                    selected = selectedTopic == topic,
                                    onClick = { selectedTopic = topic },
                                    label = { Text(topic) }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onStartMcqSession(selectedSubject, selectedTopic, selectedDifficulty, false)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_custom_mcq_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Start Filtered MCQ Practice")
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPracticeBookmarked,
                            enabled = bookmarkedMcqCount > 0,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Saved ($bookmarkedMcqCount)")
                        }
                        OutlinedButton(
                            onClick = onRetryIncorrect,
                            enabled = uiState.incorrectMcqIds.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Retry Wrong (${uiState.incorrectMcqIds.size})")
                        }
                    }
                }
            }
        }

        // Voluntary Rewarded Ad Bonus Pack (100% Optional — Core study content is always free)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                modifier = Modifier.testTag("optional_rewarded_ad_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = "Optional Scholar Reward",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Optional Scholar Bonus (${uiState.settings.scholarStars} Stars)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Voluntarily watch a short ad to unlock Bonus Board Exam Strategy Tips & earn a Scholar Star. All syllabus content remains free without ads.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onWatchOptionalRewardedAd(activity) },
                        enabled = uiState.isOnline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("watch_rewarded_ad_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (!uiState.isOnline) "Connect to Internet for Optional Video"
                            else if (uiState.settings.bonusStrategyUnlocked) "Watch Optional Ad for +1 Scholar Star"
                            else "Watch Optional Ad to Unlock Bonus Tips"
                        )
                    }

                    AnimatedVisibility(visible = uiState.settings.bonusStrategyUnlocked) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Unlocked: KSEAB Board Topper Strategy Tips",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            bonusExamTips.forEach { (title, tip) ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text(tip, style = MaterialTheme.typography.bodySmall)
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

@Composable
private fun PracticeFeatureTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
