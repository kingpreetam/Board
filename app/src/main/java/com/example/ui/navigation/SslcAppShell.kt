package com.example.ui.navigation

import android.app.Activity
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.SslcMasterApplication
import com.example.ads.SharedUnityBannerBar
import com.example.data.model.DifficultyLevel
import com.example.data.model.SubjectId
import com.example.ui.AppViewModel
import com.example.ui.StudentCloudSyncViewModel
import com.example.ui.components.PdfPreviewDialog
import com.example.ui.components.PdfPreviewSource
import com.example.ui.screens.AboutDeveloperScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.ChapterDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LbaMaterialScreen
import com.example.ui.screens.McqPracticeScreen
import com.example.ui.screens.ModelExamListScreen
import com.example.ui.screens.ModelExamRunnerScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.PyqDetailScreen
import com.example.ui.screens.PyqScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.RevisionHubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.screens.SubjectsScreen
import com.example.util.ExternalIntents

object Routes {
    const val HOME = "home"
    const val SUBJECTS = "subjects"
    const val PRACTICE = "practice"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"

    const val SUBJECT_DETAIL = "subject_detail/{subjectId}"
    const val CHAPTER_DETAIL = "chapter_detail/{chapterId}"
    const val LBA_DETAIL = "lba_detail/{chapterId}"
    const val MCQ_SESSION = "mcq_session?subject={subject}&chapter={chapter}&topic={topic}&diff={diff}&random={random}&bookmarked={bookmarked}&incorrect={incorrect}&title={title}"
    const val PYQ = "pyq"
    const val PYQ_DETAIL = "pyq_detail/{paperId}"
    const val MODEL_LIST = "model_list"
    const val MODEL_RUNNER = "model_runner/{paperId}"
    const val REVISION_HUB = "revision_hub"
    const val BOOKMARKS = "bookmarks"
    const val REMINDERS = "reminders"
    const val ABOUT_DEVELOPER = "about_developer"
    const val PRIVACY_POLICY = "privacy_policy"

    fun subjectDetail(subjectId: SubjectId) = "subject_detail/${subjectId.name}"
    fun chapterDetail(chapterId: String) = "chapter_detail/$chapterId"
    fun lbaDetail(chapterId: String) = "lba_detail/$chapterId"
    fun pyqDetail(paperId: String) = "pyq_detail/$paperId"
    fun modelRunner(paperId: String) = "model_runner/$paperId"

    fun mcqSession(
        subject: SubjectId? = null,
        chapterId: String? = null,
        topic: String? = null,
        difficulty: DifficultyLevel? = null,
        random: Boolean = false,
        bookmarked: Boolean = false,
        incorrect: Boolean = false,
        title: String = "MCQ Practice"
    ): String {
        val s = subject?.name.orEmpty()
        val c = chapterId.orEmpty()
        val t = Uri.encode(topic.orEmpty())
        val d = difficulty?.name.orEmpty()
        val ttl = Uri.encode(title)
        return "mcq_session?subject=$s&chapter=$c&topic=$t&diff=$d&random=$random&bookmarked=$bookmarked&incorrect=$incorrect&title=$ttl"
    }
}

/**
 * Determines whether the shared Unity Banner Ad should be shown on [route].
 * Enabled across Home, all 6 Subject screens & chapters, MCQ Practice hub, PYQ, Model Papers list,
 * Important Questions, Revision/Bookmarks, and Progress.
 * Explicitly disabled on active timed/answering screens (MCQ_SESSION, MODEL_RUNNER) and Settings/Info
 * screens to prevent exam interruption or accidental clicks.
 */
fun isBannerEligibleRoute(route: String?): Boolean = when (route) {
    Routes.HOME,
    Routes.SUBJECTS,
    Routes.SUBJECT_DETAIL,
    Routes.CHAPTER_DETAIL,
    Routes.LBA_DETAIL,
    Routes.PRACTICE,
    Routes.PYQ,
    Routes.PYQ_DETAIL,
    Routes.MODEL_LIST,
    Routes.REVISION_HUB,
    Routes.BOOKMARKS,
    Routes.PROGRESS -> true

    else -> false
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomTab(Routes.SUBJECTS, "Subjects", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    BottomTab(Routes.PRACTICE, "Practice", Icons.Filled.Quiz, Icons.Outlined.Quiz),
    BottomTab(Routes.PROGRESS, "Progress", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    BottomTab(Routes.SETTINGS, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
fun SslcAppShell(viewModel: AppViewModel) {
    val context = LocalContext.current
    val activity = context as? Activity
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val cloudSyncViewModel: StudentCloudSyncViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as? SslcMasterApplication
                StudentCloudSyncViewModel(app?.cloudContentRepository)
            }
        }
    )
    val cloudBundle by cloudSyncViewModel.cloudBundle.collectAsStateWithLifecycle()
    var previewPdfSource by remember { mutableStateOf<PdfPreviewSource?>(null) }

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    if (previewPdfSource != null) {
        PdfPreviewDialog(
            source = previewPdfSource!!,
            onDismiss = { previewPdfSource = null }
        )
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToastMessage()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in bottomTabs.map { it.route }
    val showBannerOnCurrentScreen = isBannerEligibleRoute(currentRoute)
    val bannerScreenTag = when (currentRoute) {
        Routes.SUBJECT_DETAIL -> "subject_${navBackStackEntry?.arguments?.getString("subjectId") ?: "unknown"}"
        Routes.CHAPTER_DETAIL -> "chapter_${navBackStackEntry?.arguments?.getString("chapterId") ?: "unknown"}"
        Routes.LBA_DETAIL -> "lba_${navBackStackEntry?.arguments?.getString("chapterId") ?: "unknown"}"
        Routes.PYQ_DETAIL -> "pyq_${navBackStackEntry?.arguments?.getString("paperId") ?: "unknown"}"
        else -> currentRoute ?: "unknown"
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp
        val showBottomNavBar = showTopLevelNav && !useRail

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SharedUnityBannerBar(
                        visibleOnCurrentScreen = showBannerOnCurrentScreen,
                        screenTag = bannerScreenTag,
                        isOnline = uiState.isOnline,
                        applySystemNavBarPadding = !showBottomNavBar
                    )
                    if (showBottomNavBar) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.testTag("bottom_navigation_bar")
                        ) {
                            bottomTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onSubjectClick = { navController.navigate(Routes.subjectDetail(it)) },
                                onChapterClick = { navController.navigate(Routes.chapterDetail(it.id)) },
                                onOpenMcqPractice = { navigateTopLevel(Routes.PRACTICE) },
                                onOpenPyq = { navController.navigate(Routes.PYQ) },
                                onOpenModelPapers = { navController.navigate(Routes.MODEL_LIST) },
                                onOpenRevisionHub = { navController.navigate(Routes.REVISION_HUB) },
                                onOpenBookmarks = { navController.navigate(Routes.BOOKMARKS) },
                                onOpenReminders = { navController.navigate(Routes.REMINDERS) },
                                onDailyQuestionAnswered = { q, idx -> viewModel.recordMcqAnswer(q, idx) }
                            )
                        }

                        composable(Routes.SUBJECTS) {
                            SubjectsScreen(
                                uiState = uiState,
                                allChapters = viewModel.curriculum.allChapters,
                                onSubjectClick = { navController.navigate(Routes.subjectDetail(it)) },
                                onChapterClick = { navController.navigate(Routes.chapterDetail(it.id)) }
                            )
                        }

                        composable(
                            route = Routes.SUBJECT_DETAIL,
                            arguments = listOf(navArgument("subjectId") { type = NavType.StringType })
                        ) { entry ->
                            val subjArg = entry.arguments?.getString("subjectId")
                            val subjectId = runCatching { SubjectId.valueOf(subjArg ?: "") }
                                .getOrDefault(SubjectId.MATHEMATICS)
                            SubjectDetailScreen(
                                subjectId = subjectId,
                                chapters = viewModel.curriculum.chaptersForSubject(subjectId),
                                completedChapterIds = uiState.completedChapterIds,
                                onBack = { navController.popBackStack() },
                                onChapterClick = { navController.navigate(Routes.chapterDetail(it.id)) },
                                onToggleChapterComplete = { viewModel.toggleChapterCompleted(it) },
                                onPracticeSubjectMcqs = { subj ->
                                    navController.navigate(
                                        Routes.mcqSession(
                                            subject = subj,
                                            title = "${subj.displayName} MCQs"
                                        )
                                    )
                                }
                            )
                        }

                        composable(
                            route = Routes.CHAPTER_DETAIL,
                            arguments = listOf(navArgument("chapterId") { type = NavType.StringType })
                        ) { entry ->
                            val chapterId = entry.arguments?.getString("chapterId").orEmpty()
                            val chapter = viewModel.curriculum.chapterById(chapterId)
                            if (chapter != null) {
                                ChapterDetailScreen(
                                    chapter = chapter,
                                    isCompleted = uiState.completedChapterIds.contains(chapter.id),
                                    bookmarkedIds = uiState.bookmarkedIds,
                                    onBack = { navController.popBackStack() },
                                    onChapterOpened = { viewModel.onChapterOpened(chapter) },
                                    onToggleComplete = { viewModel.toggleChapterCompleted(chapter) },
                                    onBookmarkChapter = {
                                        viewModel.toggleGenericBookmark(
                                            itemId = chapter.id,
                                            itemType = "CHAPTER",
                                            subjectId = chapter.subjectId,
                                            title = "Ch ${chapter.chapterNumber}: ${chapter.title}",
                                            subtitle = "${chapter.subjectId.displayName} • ${chapter.unitGroup}",
                                            answerPreview = chapter.overview
                                        )
                                    },
                                    onBookmarkQuestion = { id, title, subtitle, ans ->
                                        viewModel.toggleGenericBookmark(
                                            itemId = id,
                                            itemType = "SUBJECTIVE",
                                            subjectId = chapter.subjectId,
                                            title = title,
                                            subtitle = subtitle,
                                            answerPreview = ans
                                        )
                                    },
                                    onStartChapterMcqs = {
                                        val hasChapterMcqs = viewModel.curriculum
                                            .mcqsForFilter(chapterId = chapter.id).isNotEmpty()
                                        navController.navigate(
                                            Routes.mcqSession(
                                                subject = chapter.subjectId,
                                                chapterId = if (hasChapterMcqs) chapter.id else null,
                                                title = if (hasChapterMcqs) "${chapter.title} MCQs" else "${chapter.subjectId.displayName} MCQs"
                                            )
                                        )
                                    },
                                    onOpenLbaMaterial = {
                                        viewModel.openContentWithInterstitial(
                                            activity = activity,
                                            contentKey = "lba_${chapter.id}"
                                        ) {
                                            navController.navigate(Routes.lbaDetail(chapter.id))
                                        }
                                    }
                                )
                            }
                        }

                        composable(
                            route = Routes.LBA_DETAIL,
                            arguments = listOf(navArgument("chapterId") { type = NavType.StringType })
                        ) { entry ->
                            val chapterId = entry.arguments?.getString("chapterId").orEmpty()
                            val chapter = viewModel.curriculum.chapterById(chapterId)
                            if (chapter != null) {
                                val chapterCloudLba = remember(cloudBundle.publishedLbaMaterials, chapter.id, chapter.subjectId, chapter.chapterNumber) {
                                    cloudBundle.publishedLbaMaterials.filter {
                                        it.chapterId == chapter.id ||
                                            (it.subject == chapter.subjectId && it.chapterNumber == chapter.chapterNumber)
                                    }
                                }
                                LbaMaterialScreen(
                                    chapter = chapter,
                                    cloudLbaMaterials = chapterCloudLba,
                                    isOnline = uiState.isOnline,
                                    bookmarkedIds = uiState.bookmarkedIds,
                                    onBack = { navController.popBackStack() },
                                    onBookmarkLbaQuestion = { id, title, subtitle, ans ->
                                        viewModel.toggleGenericBookmark(
                                            itemId = id,
                                            itemType = "LBA",
                                            subjectId = chapter.subjectId,
                                            title = title,
                                            subtitle = subtitle,
                                            answerPreview = ans
                                        )
                                    },
                                    onPreviewPdf = { previewPdfSource = it }
                                )
                            }
                        }

                        composable(Routes.PRACTICE) {
                            PracticeHubScreen(
                                uiState = uiState,
                                topicsProvider = { viewModel.curriculum.topicsForSubject(it) },
                                bonusExamTips = viewModel.curriculum.bonusExamTips,
                                onStartMcqSession = { subj, topic, diff, random ->
                                    val title = when {
                                        random -> "Random SSLC Practice"
                                        topic != null -> topic
                                        subj != null -> "${subj.displayName} Practice"
                                        else -> "SSLC MCQ Practice"
                                    }
                                    navController.navigate(
                                        Routes.mcqSession(
                                            subject = subj,
                                            topic = topic,
                                            difficulty = diff,
                                            random = random,
                                            title = title
                                        )
                                    )
                                },
                                onPracticeBookmarked = {
                                    navController.navigate(
                                        Routes.mcqSession(bookmarked = true, title = "Bookmarked MCQs")
                                    )
                                },
                                onRetryIncorrect = {
                                    navController.navigate(
                                        Routes.mcqSession(incorrect = true, title = "Retry Incorrect MCQs")
                                    )
                                },
                                onOpenPyq = { navController.navigate(Routes.PYQ) },
                                onOpenModelPapers = { navController.navigate(Routes.MODEL_LIST) },
                                onOpenRevisionHub = { navController.navigate(Routes.REVISION_HUB) },
                                onOpenBookmarks = { navController.navigate(Routes.BOOKMARKS) },
                                onWatchOptionalRewardedAd = { viewModel.requestOptionalRewardedAd(it) }
                            )
                        }

                        composable(
                            route = Routes.MCQ_SESSION,
                            arguments = listOf(
                                navArgument("subject") { type = NavType.StringType; defaultValue = "" },
                                navArgument("chapter") { type = NavType.StringType; defaultValue = "" },
                                navArgument("topic") { type = NavType.StringType; defaultValue = "" },
                                navArgument("diff") { type = NavType.StringType; defaultValue = "" },
                                navArgument("random") { type = NavType.BoolType; defaultValue = false },
                                navArgument("bookmarked") { type = NavType.BoolType; defaultValue = false },
                                navArgument("incorrect") { type = NavType.BoolType; defaultValue = false },
                                navArgument("title") { type = NavType.StringType; defaultValue = "MCQ Practice" }
                            )
                        ) { entry ->
                            val args = entry.arguments
                            val subj = args?.getString("subject")?.takeIf { it.isNotBlank() }?.let {
                                runCatching { SubjectId.valueOf(it) }.getOrNull()
                            }
                            val chapterId = args?.getString("chapter")?.takeIf { it.isNotBlank() }
                            val topic = args?.getString("topic")?.takeIf { it.isNotBlank() }
                            val diff = args?.getString("diff")?.takeIf { it.isNotBlank() }?.let {
                                runCatching { DifficultyLevel.valueOf(it) }.getOrNull()
                            }
                            val random = args?.getBoolean("random") ?: false
                            val bookmarked = args?.getBoolean("bookmarked") ?: false
                            val incorrect = args?.getBoolean("incorrect") ?: false
                            val title = args?.getString("title").orEmpty().ifBlank { "MCQ Practice" }

                            val sessionQuestions = remember(subj, chapterId, topic, diff, random, bookmarked, incorrect) {
                                viewModel.buildMcqSession(subj, chapterId, topic, diff, random, bookmarked, incorrect)
                            }

                            McqPracticeScreen(
                                sessionTitle = title,
                                questions = sessionQuestions,
                                bookmarkedIds = uiState.bookmarkedIds,
                                soundEnabled = uiState.settings.soundEnabled,
                                onBack = { navController.popBackStack() },
                                onAnswerRecorded = { q, idx -> viewModel.recordMcqAnswer(q, idx) },
                                onToggleBookmark = { viewModel.toggleMcqBookmark(it) },
                                onSessionFinished = { total, correct, wrong, durationSec, activity ->
                                    viewModel.recordPracticeOrExamResult(
                                        testType = "MCQ_PRACTICE",
                                        subjectId = subj?.name ?: "ALL",
                                        title = title,
                                        totalQuestions = total,
                                        correctCount = correct,
                                        incorrectCount = wrong,
                                        marksObtained = correct,
                                        maxMarks = total,
                                        durationSeconds = durationSec
                                    )
                                    // Show frequency-capped interstitial strictly AFTER completing a full practice session
                                    if (total >= 5) {
                                        viewModel.showPostExamInterstitialIfEligible(activity)
                                    }
                                }
                            )
                        }

                        composable(Routes.PYQ) {
                            PyqScreen(
                                papers = viewModel.curriculum.allPyqPapers,
                                cloudPyqPapers = cloudBundle.publishedPyqPapers,
                                isOnline = uiState.isOnline,
                                onBack = { navController.popBackStack() },
                                onOpenPaper = { paper ->
                                    viewModel.openContentWithInterstitial(
                                        activity = activity,
                                        contentKey = "pyq_${paper.id}"
                                    ) {
                                        navController.navigate(Routes.pyqDetail(paper.id))
                                    }
                                },
                                onPreviewPdf = { previewPdfSource = it }
                            )
                        }

                        composable(
                            route = Routes.PYQ_DETAIL,
                            arguments = listOf(navArgument("paperId") { type = NavType.StringType })
                        ) { entry ->
                            val paperId = entry.arguments?.getString("paperId").orEmpty()
                            val paper = viewModel.curriculum.pyqPaperById(paperId)
                            if (paper != null) {
                                PyqDetailScreen(
                                    paper = paper,
                                    bookmarkedIds = uiState.bookmarkedIds,
                                    isOnline = uiState.isOnline,
                                    onBack = { navController.popBackStack() },
                                    onBookmarkPyq = { id, subj, title, sub, ans ->
                                        viewModel.toggleGenericBookmark(id, "PYQ", subj, title, sub, ans)
                                    }
                                )
                            }
                        }

                        composable(Routes.MODEL_LIST) {
                            ModelExamListScreen(
                                papers = viewModel.curriculum.allModelPapers,
                                cloudModelPapers = cloudBundle.publishedModelPapers,
                                isOnline = uiState.isOnline,
                                onBack = { navController.popBackStack() },
                                onSelectPaper = { paper ->
                                    viewModel.openContentWithInterstitial(
                                        activity = activity,
                                        contentKey = "model_${paper.id}"
                                    ) {
                                        navController.navigate(Routes.modelRunner(paper.id))
                                    }
                                },
                                onOpenOfficialPaper = { paper ->
                                    viewModel.openContentWithInterstitial(
                                        activity = activity,
                                        contentKey = "model_pdf_${paper.id}"
                                    ) {
                                        ExternalIntents.openWebUrl(context, paper.officialPortalUrl)
                                    }
                                },
                                onPreviewPdf = { previewPdfSource = it }
                            )
                        }

                        composable(
                            route = Routes.MODEL_RUNNER,
                            arguments = listOf(navArgument("paperId") { type = NavType.StringType })
                        ) { entry ->
                            val paperId = entry.arguments?.getString("paperId").orEmpty()
                            val paper = viewModel.curriculum.modelPaperById(paperId)
                            if (paper != null) {
                                val qs = remember(paper.id) { viewModel.modelPaperQuestions(paper) }
                                ModelExamRunnerScreen(
                                    paper = paper,
                                    questions = qs,
                                    onBack = { navController.popBackStack() },
                                    onExamCompleted = { correct, wrong, marks, maxMarks, durationSec, _ ->
                                        viewModel.recordPracticeOrExamResult(
                                            testType = "MODEL_EXAM",
                                            subjectId = paper.subjectId.name,
                                            title = paper.title,
                                            totalQuestions = qs.size,
                                            correctCount = correct,
                                            incorrectCount = wrong,
                                            marksObtained = marks,
                                            maxMarks = maxMarks,
                                            durationSeconds = durationSec
                                        )
                                    }
                                )
                            }
                        }

                        composable(Routes.REVISION_HUB) {
                            RevisionHubScreen(
                                allChapters = viewModel.curriculum.allChapters,
                                allQuestions = viewModel.curriculum.allSubjectiveQuestions(),
                                diagrams = viewModel.curriculum.allDiagrams,
                                bookmarkedIds = uiState.bookmarkedIds,
                                onBack = { navController.popBackStack() },
                                onBookmarkQuestion = { id, subj, title, sub, ans ->
                                    viewModel.toggleGenericBookmark(id, "SUBJECTIVE", subj, title, sub, ans)
                                }
                            )
                        }

                        composable(Routes.BOOKMARKS) {
                            BookmarksScreen(
                                bookmarks = uiState.bookmarks,
                                incorrectQuestions = viewModel.curriculum.mcqsByIds(uiState.incorrectMcqIds),
                                onBack = { navController.popBackStack() },
                                onRemoveBookmark = { viewModel.removeBookmark(it) },
                                onPracticeBookmarkedMcqs = {
                                    navController.navigate(Routes.mcqSession(bookmarked = true, title = "Bookmarked MCQs"))
                                },
                                onRetryIncorrectMcqs = {
                                    navController.navigate(Routes.mcqSession(incorrect = true, title = "Retry Incorrect MCQs"))
                                }
                            )
                        }

                        composable(Routes.PROGRESS) {
                            ProgressScreen(
                                uiState = uiState,
                                onPracticeWeakTopic = { subj, topic ->
                                    navController.navigate(Routes.mcqSession(subject = subj, topic = topic, title = topic))
                                },
                                onStartQuickPractice = { navigateTopLevel(Routes.PRACTICE) }
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                uiState = uiState,
                                cloudBundle = cloudBundle,
                                onSetTheme = { viewModel.setThemePreference(it) },
                                onSetSoundEnabled = { viewModel.setSoundEnabled(it) },
                                onOpenReminders = { navController.navigate(Routes.REMINDERS) },
                                onOpenAboutDeveloper = { navController.navigate(Routes.ABOUT_DEVELOPER) },
                                onOpenPrivacyPolicy = { navController.navigate(Routes.PRIVACY_POLICY) },
                                onResetProgress = { viewModel.resetAllProgress() }
                            )
                        }

                        composable(Routes.REMINDERS) {
                            RemindersScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onToggleMasterNotifications = { viewModel.setNotificationsEnabled(it) },
                                onUpdateDailyTarget = { viewModel.setDailyTarget(it) },
                                onAddReminder = { title, subj, type, hr, min, msg ->
                                    viewModel.addReminder(title, subj, type, hr, min, msg)
                                },
                                onToggleReminder = { rem, enabled -> viewModel.toggleReminder(rem, enabled) },
                                onDeleteReminder = { viewModel.deleteReminder(it) }
                            )
                        }

                        composable(Routes.ABOUT_DEVELOPER) {
                            AboutDeveloperScreen(onBack = { navController.popBackStack() })
                        }

                        composable(Routes.PRIVACY_POLICY) {
                            PrivacyPolicyScreen(
                                consentGranted = uiState.settings.privacyConsentGranted,
                                onUpdateConsent = { activity, granted -> viewModel.setPrivacyConsent(activity, granted) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
