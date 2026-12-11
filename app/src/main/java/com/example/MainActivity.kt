package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.localization.AppLocalization
import com.example.localization.LocalAppStrings
import com.example.model.ThemeMode
import com.example.ui.screens.*
import com.example.ui.theme.CVoraTheme
import com.example.viewmodel.CvoraViewModel
import kotlinx.coroutines.delay

object CvoraRoutes {
    const val HOME = "home"
    const val TEMPLATES = "templates"
    const val CREATE = "create"
    const val DOCUMENTS = "documents"
    const val SETTINGS = "settings"
    const val LIVE_EDITOR = "live_editor"
    const val COVER_LETTER = "cover_letter"
    const val ATS_CHECKER = "ats_checker"
    const val AI_ASSISTANT = "ai_assistant"
    const val IMPORT_CV = "import_cv"
    const val CAREER_TOOLS = "career_tools"
}

class MainActivity : FragmentActivity() {

    private fun launchBiometricPrompt(onSuccess: () -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock CVora")
            .setSubtitle("Verify your identity to access saved resumes")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
            .build()
        prompt.authenticate(info)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CvoraViewModel = viewModel()
            val settings by viewModel.settings.collectAsState()
            val activeCv by viewModel.activeCv.collectAsState()
            val activeResumes by viewModel.activeResumes.collectAsState()
            val statusMessage by viewModel.statusMessage.collectAsState()
            val isUnlocked by viewModel.isUnlocked.collectAsState()

            var showSplash by remember { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                delay(1100)
                showSplash = false
            }

            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            val uiStrings = remember(settings.appLanguage) { AppLocalization.getUiStrings(settings.appLanguage) }
            val layoutDirection = if (uiStrings.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            CVoraTheme(darkTheme = darkTheme, isArabic = uiStrings.isRtl) {
                CompositionLocalProvider(
                    LocalAppStrings provides uiStrings,
                    LocalLayoutDirection provides layoutDirection
                ) {
                    val navController = rememberNavController()
                    val backStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = backStackEntry?.destination?.route ?: CvoraRoutes.HOME
                    val snackbarHostState = remember { SnackbarHostState() }
                    var showExportSheet by remember { mutableStateOf(false) }

                    LaunchedEffect(statusMessage) {
                        statusMessage?.let { msg ->
                            snackbarHostState.showSnackbar(msg)
                            viewModel.clearStatusMessage()
                        }
                    }

                    val topLevelRoutes = setOf(
                        CvoraRoutes.HOME,
                        CvoraRoutes.TEMPLATES,
                        CvoraRoutes.CREATE,
                        CvoraRoutes.DOCUMENTS,
                        CvoraRoutes.SETTINGS
                    )

                    if (settings.biometricLockEnabled && !isUnlocked && !showSplash) {
                        LaunchedEffect(Unit) {
                            launchBiometricPrompt { viewModel.markUnlocked() }
                        }
                        Surface(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(32.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.height(16.dp))
                                Text("CVora is Locked", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text("Biometric privacy protection is enabled.", style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(20.dp))
                                Button(onClick = { launchBiometricPrompt { viewModel.markUnlocked() } }) {
                                    Text("Unlock with Biometrics")
                                }
                            }
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Scaffold(
                                contentWindowInsets = WindowInsets.safeDrawing,
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                bottomBar = {
                                    if (currentRoute in topLevelRoutes) {
                                        NavigationBar(windowInsets = WindowInsets.navigationBars) {
                                            NavigationBarItem(
                                                selected = currentRoute == CvoraRoutes.HOME,
                                                onClick = { navController.navigate(CvoraRoutes.HOME) { launchSingleTop = true } },
                                                icon = { Icon(if (currentRoute == CvoraRoutes.HOME) Icons.Filled.Home else Icons.Outlined.Home, contentDescription = uiStrings.navHome) },
                                                label = { Text(uiStrings.navHome, maxLines = 1) },
                                                modifier = Modifier.testTag("nav_home")
                                            )
                                            NavigationBarItem(
                                                selected = currentRoute == CvoraRoutes.TEMPLATES,
                                                onClick = { navController.navigate(CvoraRoutes.TEMPLATES) { launchSingleTop = true } },
                                                icon = { Icon(if (currentRoute == CvoraRoutes.TEMPLATES) Icons.Filled.AutoAwesomeMosaic else Icons.Outlined.AutoAwesomeMosaic, contentDescription = uiStrings.navTemplates) },
                                                label = { Text(uiStrings.navTemplates, maxLines = 1) },
                                                modifier = Modifier.testTag("nav_templates")
                                            )
                                            NavigationBarItem(
                                                selected = currentRoute == CvoraRoutes.CREATE,
                                                onClick = { navController.navigate(CvoraRoutes.CREATE) { launchSingleTop = true } },
                                                icon = { Icon(if (currentRoute == CvoraRoutes.CREATE) Icons.Filled.EditNote else Icons.Outlined.EditNote, contentDescription = uiStrings.navCreate) },
                                                label = { Text(uiStrings.navCreate, maxLines = 1) },
                                                modifier = Modifier.testTag("nav_create")
                                            )
                                            NavigationBarItem(
                                                selected = currentRoute == CvoraRoutes.DOCUMENTS,
                                                onClick = { navController.navigate(CvoraRoutes.DOCUMENTS) { launchSingleTop = true } },
                                                icon = { Icon(if (currentRoute == CvoraRoutes.DOCUMENTS) Icons.Filled.FolderCopy else Icons.Outlined.FolderCopy, contentDescription = uiStrings.navDocuments) },
                                                label = { Text(uiStrings.navDocuments, maxLines = 1) },
                                                modifier = Modifier.testTag("nav_documents")
                                            )
                                            NavigationBarItem(
                                                selected = currentRoute == CvoraRoutes.SETTINGS,
                                                onClick = { navController.navigate(CvoraRoutes.SETTINGS) { launchSingleTop = true } },
                                                icon = { Icon(if (currentRoute == CvoraRoutes.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings, contentDescription = uiStrings.navSettings) },
                                                label = { Text(uiStrings.navSettings, maxLines = 1) },
                                                modifier = Modifier.testTag("nav_settings")
                                            )
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                NavHost(
                                    navController = navController,
                                    startDestination = CvoraRoutes.HOME,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    composable(CvoraRoutes.HOME) {
                                        HomeDashboardScreen(
                                            recentResumes = activeResumes,
                                            onCreateNewCv = {
                                                viewModel.createNewCv()
                                                navController.navigate(CvoraRoutes.CREATE)
                                            },
                                            onOpenDocuments = { navController.navigate(CvoraRoutes.DOCUMENTS) },
                                            onOpenTemplates = { navController.navigate(CvoraRoutes.TEMPLATES) },
                                            onOpenCoverLetters = {
                                                viewModel.createNewCoverLetter(activeResumes.firstOrNull())
                                                navController.navigate(CvoraRoutes.COVER_LETTER)
                                            },
                                            onOpenImportCv = { navController.navigate(CvoraRoutes.IMPORT_CV) },
                                            onOpenAtsChecker = { navController.navigate(CvoraRoutes.ATS_CHECKER) },
                                            onOpenAiAssistant = { navController.navigate(CvoraRoutes.AI_ASSISTANT) },
                                            onOpenCareerTools = { navController.navigate(CvoraRoutes.CAREER_TOOLS) },
                                            onOpenSettings = { navController.navigate(CvoraRoutes.SETTINGS) },
                                            onOpenCv = { cv ->
                                                viewModel.openCv(cv)
                                                navController.navigate(CvoraRoutes.CREATE)
                                            },
                                            onLoadProfessionExample = { ex ->
                                                viewModel.createCvFromProfessionExample(ex)
                                                navController.navigate(CvoraRoutes.CREATE)
                                            }
                                        )
                                    }

                                    composable(CvoraRoutes.TEMPLATES) {
                                        TemplatesScreen(
                                            activeCv = activeCv,
                                            onSelectTemplate = { tmpl ->
                                                viewModel.switchTemplate(tmpl.id)
                                                navController.navigate(CvoraRoutes.LIVE_EDITOR)
                                            },
                                            onCreateWithTemplate = { tmpl ->
                                                viewModel.createNewCv(tmpl.id)
                                                navController.navigate(CvoraRoutes.CREATE)
                                            }
                                        )
                                    }

                                    composable(CvoraRoutes.CREATE) {
                                        CvBuilderScreen(
                                            viewModel = viewModel,
                                            onOpenLiveEditor = { navController.navigate(CvoraRoutes.LIVE_EDITOR) },
                                            onOpenExport = { showExportSheet = true },
                                            onOpenAiAssistant = { navController.navigate(CvoraRoutes.AI_ASSISTANT) },
                                            onOpenAtsChecker = { navController.navigate(CvoraRoutes.ATS_CHECKER) }
                                        )
                                    }

                                    composable(CvoraRoutes.DOCUMENTS) {
                                        MyDocumentsScreen(
                                            viewModel = viewModel,
                                            onOpenCv = { cv ->
                                                viewModel.openCv(cv)
                                                navController.navigate(CvoraRoutes.CREATE)
                                            },
                                            onOpenCoverLetter = { cl ->
                                                viewModel.openCoverLetter(cl)
                                                navController.navigate(CvoraRoutes.COVER_LETTER)
                                            },
                                            onCreateNewCv = {
                                                viewModel.createNewCv()
                                                navController.navigate(CvoraRoutes.CREATE)
                                            },
                                            onCreateNewCoverLetter = {
                                                viewModel.createNewCoverLetter(activeResumes.firstOrNull())
                                                navController.navigate(CvoraRoutes.COVER_LETTER)
                                            },
                                            onImportCv = { navController.navigate(CvoraRoutes.IMPORT_CV) },
                                            onExportCv = { cv ->
                                                viewModel.openCv(cv)
                                                showExportSheet = true
                                            }
                                        )
                                    }

                                    composable(CvoraRoutes.SETTINGS) {
                                        SettingsScreen(viewModel = viewModel)
                                    }

                                    composable(CvoraRoutes.LIVE_EDITOR) {
                                        LiveEditorAndCustomizeScreen(
                                            viewModel = viewModel,
                                            onBack = { navController.popBackStack() },
                                            onOpenExport = { showExportSheet = true },
                                            onOpenTemplates = { navController.navigate(CvoraRoutes.TEMPLATES) }
                                        )
                                    }

                                    composable(CvoraRoutes.COVER_LETTER) {
                                        CoverLetterScreen(
                                            viewModel = viewModel,
                                            onBack = { navController.popBackStack() }
                                        )
                                    }

                                    composable(CvoraRoutes.ATS_CHECKER) {
                                        AtsCheckerScreen(
                                            viewModel = viewModel,
                                            onBack = { navController.popBackStack() }
                                        )
                                    }

                                    composable(CvoraRoutes.AI_ASSISTANT) {
                                        AiAssistantScreen(
                                            viewModel = viewModel,
                                            onBack = { navController.popBackStack() }
                                        )
                                    }

                                    composable(CvoraRoutes.IMPORT_CV) {
                                        ImportCvScreen(
                                            viewModel = viewModel,
                                            onBack = { navController.popBackStack() },
                                            onSavedToBuilder = {
                                                navController.navigate(CvoraRoutes.CREATE) {
                                                    popUpTo(CvoraRoutes.HOME)
                                                }
                                            }
                                        )
                                    }

                                    composable(CvoraRoutes.CAREER_TOOLS) {
                                        CareerToolsScreen(
                                            viewModel = viewModel,
                                            onBack = { navController.popBackStack() }
                                        )
                                    }
                                }
                            }

                            if (showExportSheet) {
                                ExportCvBottomSheet(
                                    cv = activeCv,
                                    defaultFormat = settings.defaultExportFormat,
                                    viewModel = viewModel,
                                    onDismiss = { showExportSheet = false }
                                )
                            }

                            SplashScreenOverlay(visible = showSplash)
                        }
                    }
                }
            }
        }
    }
}
