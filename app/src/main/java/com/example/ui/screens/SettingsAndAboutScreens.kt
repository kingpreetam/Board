package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.Intent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.rememberCoroutineScope
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.admin.AdminActivity
import com.example.ads.UnityAdsManager
import com.example.ads.UnityBannerManager
import com.example.data.cloud.GoogleAuthManager
import com.example.data.cloud.StudentCloudBundle
import com.example.ui.AppUiState
import com.example.ui.components.InstagramDeveloperCard
import com.example.ui.theme.ThemePreference
import com.example.util.ExternalIntents

@Composable
fun SettingsScreen(
    uiState: AppUiState,
    cloudBundle: StudentCloudBundle = StudentCloudBundle(),
    onSetTheme: (ThemePreference) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onOpenReminders: () -> Unit,
    onOpenAboutDeveloper: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var authBusy by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }
    val bannerState by UnityBannerManager.bannerState.collectAsStateWithLifecycle()

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Study Progress?") },
            text = {
                Text("This will permanently clear your completed chapters, MCQ accuracy history, saved bookmarks, and completed test scores on this device. Study reminders will remain intact.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_reset_progress_btn")
                ) {
                    Text("Reset Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Settings & Preferences",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Karnataka SSLC Master 2027 • Version ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Live Cloud Material Synchronization Card (Student Google Sign-In)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (cloudBundle.isSignedIn) Icons.Filled.CloudDone else Icons.Filled.CloudSync,
                            contentDescription = "Cloud sync",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (cloudBundle.isSignedIn) "Live Cloud Sync Active" else "Live Cloud Study Updates",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            val totalPublished = cloudBundle.publishedModelPapers.size +
                                cloudBundle.publishedLbaMaterials.size +
                                cloudBundle.publishedPyqPapers.size
                            Text(
                                text = if (cloudBundle.isSignedIn) {
                                    "Signed in as ${cloudBundle.userEmail ?: "Student"} • $totalPublished live published materials synced"
                                } else {
                                    "Sign in with Google to automatically receive newly published Model Papers, LBA PDFs, and PYQs from the cloud."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (authError != null) {
                        Text(
                            text = authError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    if (cloudBundle.isSignedIn) {
                        TextButton(
                            onClick = {
                                GoogleAuthManager.signOut(credentialManager, scope)
                            },
                            modifier = Modifier.testTag("student_cloud_signout_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sign Out of Cloud Sync")
                        }
                    } else {
                        Button(
                            onClick = {
                                if (activity == null) return@Button
                                authBusy = true
                                authError = null
                                GoogleAuthManager.launchInteractiveSignIn(
                                    activity = activity,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onAuthSuccess = { authBusy = false },
                                    onAuthError = { msg ->
                                        authBusy = false
                                        authError = msg
                                    },
                                    onAuthCancelled = { authBusy = false }
                                )
                            },
                            enabled = !authBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_cloud_signin_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (authBusy) "Signing in…" else "Sign in with Google for Live Updates")
                        }
                    }
                }
            }
        }

        // Administrator Version Entrypoint (Protected by Firebase Auth & Super Admin Rules)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        context.startActivity(Intent(context, AdminActivity::class.java))
                    }
                    .testTag("settings_open_admin_console_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.AdminPanelSettings,
                        contentDescription = "Admin Console",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Version • Content Manager",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Super Administrator (${ExternalIntents.DEVELOPER_NAME}) • Upload & publish Model Papers, LBA & PYQs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }
        }

        // Theme Appearance Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Appearance Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Switch comfortably between Light and Dark study modes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            ThemePreference.LIGHT to "Light",
                            ThemePreference.DARK to "Dark",
                            ThemePreference.SYSTEM to "System"
                        ).forEach { (pref, label) ->
                            FilterChip(
                                selected = uiState.settings.themePreference == pref,
                                onClick = { onSetTheme(pref) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("theme_chip_${pref.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // Study Preferences & Links
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    SettingsNavRow(
                        icon = Icons.Filled.NotificationsActive,
                        title = "Study Reminders & Notifications",
                        subtitle = "${uiState.reminders.count { it.isEnabled }} active reminder(s) • Daily goal ${uiState.settings.dailyQuestionTarget} Qs",
                        testTag = "settings_reminders_row",
                        onClick = onOpenReminders
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.VolumeUp, contentDescription = "Sound", tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Answer Sound Feedback", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Play subtle tone on correct/incorrect MCQ check", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = uiState.settings.soundEnabled,
                            onCheckedChange = onSetSoundEnabled,
                            modifier = Modifier.testTag("settings_sound_switch")
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsNavRow(
                        icon = Icons.Filled.PrivacyTip,
                        title = "Student Privacy Policy & Ad Safety",
                        subtitle = "Google Play Families compliant • Non-behavioral contextual ads",
                        testTag = "settings_privacy_row",
                        onClick = onOpenPrivacyPolicy
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsNavRow(
                        icon = Icons.Filled.Code,
                        title = "About Developer",
                        subtitle = "Created by ${ExternalIntents.DEVELOPER_NAME} (${ExternalIntents.INSTAGRAM_HANDLE})",
                        testTag = "settings_about_dev_row",
                        onClick = onOpenAboutDeveloper
                    )
                }
            }
        }

        // Prominent Developer Instagram Card
        item {
            InstagramDeveloperCard()
        }

        // About Application & Unity Ads SDK Status Diagnostics
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, contentDescription = "About app", tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("About Application", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Karnataka SSLC Master 2027 is an offline-ready Class 10 educational companion built for Karnataka State Board (KSEAB) students for the 2026–2027 academic year.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("Version: ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.labelMedium)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    Text("Unity Ads SDK Diagnostics", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    val bannerErrorLine = if (bannerState.lastErrorCode != null || bannerState.lastErrorMessage != null) {
                        "\nBanner Error: [${bannerState.lastErrorCode ?: "UNKNOWN"}] ${bannerState.lastErrorMessage.orEmpty()}"
                    } else {
                        ""
                    }
                    Text(
                        text = "Game ID: ${UnityAdsManager.UNITY_GAME_ID} • Test Mode: ${UnityAdsManager.UNITY_TEST_MODE}\n" +
                            "Status: ${uiState.adDiagnostics.lastInitStatus}\n" +
                            "Non-behavioral (Student Safe): ${uiState.adDiagnostics.nonBehavioralConfigured}\n" +
                            "Banner (${UnityBannerManager.BANNER_PLACEMENT_ID}): ${uiState.adDiagnostics.bannerStatusLabel} (${bannerState.status.name})$bannerErrorLine\n" +
                            "Interstitial Ready: ${uiState.adDiagnostics.isInterstitialReady} • Rewarded Ready: ${uiState.adDiagnostics.isRewardedReady}\n" +
                            "Last Event: ${uiState.adDiagnostics.lastEventLog}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Danger Zone: Reset Progress
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showResetDialog = true }
                    .testTag("settings_reset_progress_btn")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = "Reset progress", tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Reset Study Progress", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        Text("Clear chapters completed, MCQ stats, bookmarks & test history", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutDeveloperScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("about_developer_screen")
    ) {
        TopAppBar(
            title = { Text("About Developer") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_fg_1796831717977),
                            contentDescription = "Karnataka SSLC Master 2027 Logo",
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Karnataka SSLC Master 2027",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Version ${BuildConfig.VERSION_NAME} • Academic Year 2026–2027",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Developer Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        InfoLine("Application", "Karnataka SSLC Master 2027")
                        InfoLine("Created by", ExternalIntents.DEVELOPER_NAME)
                        InfoLine("Instagram", ExternalIntents.INSTAGRAM_HANDLE)
                        InfoLine("Version", BuildConfig.VERSION_NAME)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = "Developer Introduction",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Preetam Badiger is an independent Android application developer passionate about creating clean, accessible, and distraction-free learning tools for Karnataka students. Karnataka SSLC Master 2027 was crafted to empower Class 10 students across Karnataka with structured offline study notes, conceptual MCQs, timed model papers, and smart revision reminders.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                InstagramDeveloperCard()
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    consentGranted: Boolean,
    onUpdateConsent: (Activity?, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val activity = LocalContext.current as? Activity

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("privacy_policy_screen")
    ) {
        TopAppBar(
            title = { Text("Student Privacy & Policy") },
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
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Contextual Non-Behavioral Ads Consent", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "This app enforces non-behavioral (non-personalized) advertising flags to protect school students and minors.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(
                            checked = consentGranted,
                            onCheckedChange = { onUpdateConsent(activity, it) }
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Privacy Policy — Karnataka SSLC Master 2027", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        PolicyBlock(
                            "1. Zero Personal Data Collection",
                            "Karnataka SSLC Master 2027 is designed for Class 10 school students, including minors. We do not collect, require, or transmit student names, phone numbers, email addresses, location data, photos, or account logins."
                        )
                        PolicyBlock(
                            "2. Local Offline Storage",
                            "All chapter completion records, MCQ attempts, bookmarks, model exam scores, and study reminders are stored exclusively on your Android device using local Room database and DataStore preferences. You can clear all data at any time from Settings."
                        )
                        PolicyBlock(
                            "3. Google Play Families & Safe Advertising",
                            "Unity Ads is configured in strict non-behavioral mode (user.nonbehavioral = true) before SDK initialization. Advertisements never interrupt active exams or MCQs, are placed clearly away from navigation controls to prevent accidental clicks, and rewarded videos are 100% optional."
                        )
                        PolicyBlock(
                            "4. External Educational & Social Links",
                            "Official KSEAB/KTBS textbook and question paper links open in your external browser on karnataka.gov.in portals. The developer Instagram link opens @king_preetam_45 only when explicitly tapped."
                        )
                        PolicyBlock(
                            "5. Contact Developer",
                            "Developer: Preetam Badiger • Instagram: @king_preetam_45"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PolicyBlock(heading: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(heading, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
