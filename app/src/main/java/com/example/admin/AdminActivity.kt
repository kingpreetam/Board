package com.example.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.SslcMasterApplication
import com.example.data.cloud.CloudContentRepository
import com.example.data.cloud.GoogleAuthManager
import com.example.ui.components.PdfPreviewDialog
import com.example.ui.components.PdfPreviewSource
import com.example.ui.theme.SslcMasterTheme
import com.example.ui.theme.ThemePreference
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class AdminSection(val label: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Filled.Dashboard),
    MODEL_PAPERS("Model 1–24", Icons.Filled.Description),
    LBA("LBA", Icons.AutoMirrored.Filled.Assignment),
    PYQ("PYQ", Icons.Filled.LibraryBooks),
    CHAPTERS("Chapters", Icons.AutoMirrored.Filled.MenuBook),
    AUDIT("Audit", Icons.Filled.Security)
}

class AdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SslcMasterTheme(themePreference = ThemePreference.SYSTEM) {
                AdminRootGate(onExitToStudentApp = { finish() })
            }
        }
    }
}

@Composable
private fun AdminRootGate(onExitToStudentApp: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val currentUser by GoogleAuthManager.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val user = currentUser
    if (user == null) {
        // Unauthenticated: render AdminLoginScreen only; zero Firestore listeners attached.
        AdminLoginScreen(onExitToStudentApp = onExitToStudentApp)
        return
    }

    var isVerifyingRole by remember(user.uid) { mutableStateOf(true) }
    var isAuthorizedAdmin by remember(user.uid) { mutableStateOf(false) }

    LaunchedEffect(user.uid, user.email, user.isEmailVerified) {
        isVerifyingRole = true
        val db = FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
        isAuthorizedAdmin = GoogleAuthManager.verifyAdminAuthorization(user, db)
        isVerifyingRole = false
    }

    when {
        isVerifyingRole -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("Verifying Super Administrator session…")
                }
            }
        }
        !isAuthorizedAdmin -> {
            AdminAccessDeniedScreen(
                signedInEmail = user.email ?: user.uid,
                onSignOutAndSwitch = {
                    GoogleAuthManager.signOut(credentialManager, scope)
                },
                onExitToStudentApp = onExitToStudentApp
            )
        }
        else -> {
            // Key composition and AdminViewModel by user.uid so switching accounts tears down listeners cleanly
            key(user.uid) {
                val adminViewModel: AdminViewModel = viewModel(
                    key = user.uid,
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY]) as SslcMasterApplication
                            val dbId = app.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(dbId)
                            AdminViewModel(
                                cloudRepository = CloudContentRepository(db),
                                curriculumRepository = app.curriculumRepository,
                                adminUid = user.uid,
                                adminEmail = user.email ?: GoogleAuthManager.SUPER_ADMIN_EMAIL
                            )
                        }
                    }
                )
                AdminConsoleShell(
                    viewModel = adminViewModel,
                    adminEmail = user.email ?: GoogleAuthManager.SUPER_ADMIN_EMAIL,
                    onSignOut = {
                        GoogleAuthManager.signOut(credentialManager, scope)
                    },
                    onExitToStudentApp = onExitToStudentApp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminConsoleShell(
    viewModel: AdminViewModel,
    adminEmail: String,
    onSignOut: () -> Unit,
    onExitToStudentApp: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentSectionName by rememberSaveable { mutableStateOf(AdminSection.DASHBOARD.name) }
    val currentSection = AdminSection.entries.firstOrNull { it.name == currentSectionName } ?: AdminSection.DASHBOARD
    var previewSource by remember { mutableStateOf<PdfPreviewSource?>(null) }

    // Sub-screen BackHandler returns to Admin Dashboard before exiting Activity
    BackHandler(enabled = currentSection != AdminSection.DASHBOARD) {
        currentSectionName = AdminSection.DASHBOARD.name
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    if (previewSource != null) {
        PdfPreviewDialog(
            source = previewSource!!,
            onDismiss = { previewSource = null }
        )
    }

    val navBarItems = listOf(
        AdminSection.DASHBOARD,
        AdminSection.MODEL_PAPERS,
        AdminSection.LBA,
        AdminSection.PYQ,
        AdminSection.CHAPTERS
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentSection) {
                            AdminSection.DASHBOARD -> "SSLC Master 2027 • Admin"
                            AdminSection.MODEL_PAPERS -> "Model Papers (1–24)"
                            AdminSection.LBA -> "LBA Materials"
                            AdminSection.PYQ -> "PYQ Papers"
                            AdminSection.CHAPTERS -> "Textbook Chapters"
                            AdminSection.AUDIT -> "Upload Audit Logs"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (currentSection != AdminSection.DASHBOARD) {
                                currentSectionName = AdminSection.DASHBOARD.name
                            } else {
                                onExitToStudentApp()
                            }
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (currentSection != AdminSection.DASHBOARD) "Back to Admin Dashboard" else "Back to Student App"
                        )
                    }
                },
                actions = {
                    if (currentSection != AdminSection.AUDIT) {
                        IconButton(onClick = { currentSectionName = AdminSection.AUDIT.name }) {
                            Icon(Icons.Filled.Security, contentDescription = "View Upload Audit Logs")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                navBarItems.forEach { section ->
                    NavigationBarItem(
                        selected = currentSection == section,
                        onClick = { currentSectionName = section.name },
                        icon = { Icon(section.icon, contentDescription = section.label) },
                        label = { Text(section.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        val contentMod = Modifier.padding(innerPadding)
        when (currentSection) {
            AdminSection.DASHBOARD -> AdminDashboardScreen(
                uiState = uiState,
                adminEmail = adminEmail,
                onNavigateModelPapers = { currentSectionName = AdminSection.MODEL_PAPERS.name },
                onNavigateLba = { currentSectionName = AdminSection.LBA.name },
                onNavigatePyqs = { currentSectionName = AdminSection.PYQ.name },
                onNavigateChapters = { currentSectionName = AdminSection.CHAPTERS.name },
                onNavigateAuditLogs = { currentSectionName = AdminSection.AUDIT.name },
                onPreviewPdf = { previewSource = it },
                onSignOut = onSignOut,
                modifier = contentMod
            )
            AdminSection.MODEL_PAPERS -> AdminModelPapersScreen(
                uiState = uiState,
                viewModel = viewModel,
                onPreviewPdf = { previewSource = it },
                modifier = contentMod
            )
            AdminSection.LBA -> AdminLbaScreen(
                uiState = uiState,
                viewModel = viewModel,
                onPreviewPdf = { previewSource = it },
                modifier = contentMod
            )
            AdminSection.PYQ -> AdminPyqScreen(
                uiState = uiState,
                viewModel = viewModel,
                onPreviewPdf = { previewSource = it },
                modifier = contentMod
            )
            AdminSection.CHAPTERS -> AdminChaptersScreen(
                uiState = uiState,
                viewModel = viewModel,
                onPreviewPdf = { previewSource = it },
                modifier = contentMod
            )
            AdminSection.AUDIT -> AdminAuditLogsScreen(
                logs = uiState.auditLogs,
                modifier = contentMod
            )
        }
    }
}
