package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.StudyReminderEntity
import com.example.data.model.SubjectId
import com.example.reminders.ReminderScheduler
import com.example.ui.AppUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RemindersScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onToggleMasterNotifications: (Boolean) -> Unit,
    onUpdateDailyTarget: (Int) -> Unit,
    onAddReminder: (title: String, subject: SubjectId?, type: String, hour: Int, minute: Int, message: String) -> Unit,
    onToggleReminder: (StudyReminderEntity, Boolean) -> Unit,
    onDeleteReminder: (Int) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var permissionNotice by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionNotice = if (granted) {
            "Notification permission granted! Study reminders are active."
        } else {
            "Notification permission denied. You can enable it later in Android system settings."
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("Evening SSLC Revision") }
        var reminderType by remember { mutableStateOf("SUBJECT") }
        var selectedSubject by remember { mutableStateOf<SubjectId?>(SubjectId.MATHEMATICS) }
        var hour by remember { mutableIntStateOf(18) }
        var minute by remember { mutableIntStateOf(30) }
        var message by remember { mutableStateOf("Revise formulas, definitions & practice 10 MCQs!") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New Smart Study Reminder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Reminder Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Type", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("DAILY", "SUBJECT", "REVISION").forEach { t ->
                            FilterChip(
                                selected = reminderType == t,
                                onClick = { reminderType = t },
                                label = { Text(t) }
                            )
                        }
                    }
                    if (reminderType == "SUBJECT") {
                        Text("Subject", style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SubjectId.entries.forEach { subj ->
                                FilterChip(
                                    selected = selectedSubject == subj,
                                    onClick = { selectedSubject = subj },
                                    label = { Text(subj.shortName) }
                                )
                            }
                        }
                    }
                    Text(
                        text = "Time: %02d:%02d".format(hour, minute),
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { hour = (hour + 1) % 24 }, modifier = Modifier.weight(1f)) {
                            Text("+1 Hr")
                        }
                        OutlinedButton(onClick = { minute = (minute + 15) % 60 }, modifier = Modifier.weight(1f)) {
                            Text("+15 Min")
                        }
                    }
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Study Note / Message") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        onAddReminder(
                            title.ifBlank { "SSLC Study Reminder" },
                            if (reminderType == "SUBJECT") selectedSubject else null,
                            reminderType,
                            hour,
                            minute,
                            message.ifBlank { "Time for Karnataka SSLC 2027 study!" }
                        )
                        showAddDialog = false
                    },
                    modifier = Modifier.testTag("confirm_add_reminder_btn")
                ) {
                    Text("Save Reminder")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        modifier = Modifier.testTag("reminders_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Smart Study Reminders", style = MaterialTheme.typography.titleLarge)
                        Text("Persists across app restarts & device reboots", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_reminder_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add study reminder")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            permissionNotice?.let { msg ->
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            // Countdown + Master Switch + Daily Target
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Enable Study Notifications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${uiState.daysToExam} days until SSLC 2027 Exams", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            Switch(
                                checked = uiState.settings.notificationsEnabled,
                                onCheckedChange = { enabled ->
                                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    onToggleMasterNotifications(enabled)
                                },
                                modifier = Modifier.testTag("master_notifications_switch")
                            )
                        }

                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Daily MCQ Study Target", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${uiState.settings.dailyQuestionTarget} Qs / day",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = uiState.settings.dailyQuestionTarget.toFloat(),
                                onValueChange = { onUpdateDailyTarget(it.roundToInt()) },
                                valueRange = 5f..50f,
                                steps = 8
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                val sent = ReminderScheduler.showReminderNotification(
                                    context = context,
                                    notificationId = 9099,
                                    title = "Karnataka SSLC Master 2027",
                                    message = "Great! Your study reminders are active (${uiState.daysToExam} days to SSLC 2027)."
                                )
                                permissionNotice = if (sent) {
                                    "Test study notification sent!"
                                } else {
                                    "Grant notification permission to display alerts."
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Send Test Study Notification")
                        }
                    }
                }
            }

            item {
                Text("Scheduled Reminders (${uiState.reminders.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            items(uiState.reminders, key = { it.id }) { rem ->
                val timeStr = "%02d:%02d".format(rem.hour, rem.minute)
                val subjectTag = rem.subjectId?.let { runCatching { SubjectId.valueOf(it).displayName }.getOrNull() } ?: "All Subjects"
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = timeStr,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rem.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${rem.reminderType} • $subjectTag", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(rem.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = rem.isEnabled,
                            onCheckedChange = { onToggleReminder(rem, it) }
                        )
                        IconButton(onClick = { onDeleteReminder(rem.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete reminder", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
