package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.localization.LocalAppStrings
import com.example.localization.SUPPORTED_LANGUAGES
import com.example.model.ExportFormat
import com.example.model.PaperSize
import com.example.model.ThemeMode
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate500
import com.example.viewmodel.CvoraViewModel
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: CvoraViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val settings by viewModel.settings.collectAsState()
    val resumes by viewModel.allResumes.collectAsState()
    val coverLetters by viewModel.allCoverLetters.collectAsState()

    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var infoDialogTitle by remember { mutableStateOf<String?>(null) }
    var infoDialogBody by remember { mutableStateOf("") }
    var pendingBackup by remember { mutableStateOf<String?>(null) }

    val backupCreateLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingBackup
        if (uri != null && json != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
            }.onSuccess {
                Toast.makeText(context, "Backup saved", Toast.LENGTH_SHORT).show()
            }
        }
        pendingBackup = null
    }

    val backupRestoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (json.isNotBlank()) viewModel.restoreBackupFromJson(json)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(strings.settings, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        // Language & RTL
        item {
            SettingsCard("Language & Region") {
                Text("App Interface Language (Arabic switches to full RTL)", style = MaterialTheme.typography.labelMedium, color = Slate500)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SUPPORTED_LANGUAGES) { lang ->
                        FilterChip(
                            selected = settings.appLanguage == lang.code,
                            onClick = { viewModel.updateSettings { it.copy(appLanguage = lang.code) } },
                            label = { Text(lang.nativeName) },
                            modifier = Modifier.testTag("settings_app_lang_${lang.code}")
                        )
                    }
                }
                HorizontalDivider()
                Text("Default Resume Content Language", style = MaterialTheme.typography.labelMedium, color = Slate500)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SUPPORTED_LANGUAGES) { lang ->
                        FilterChip(
                            selected = settings.defaultResumeLanguage == lang.code,
                            onClick = { viewModel.updateSettings { it.copy(defaultResumeLanguage = lang.code) } },
                            label = { Text(lang.nativeName) }
                        )
                    }
                }
            }
        }

        // Appearance & Document Defaults
        item {
            SettingsCard("Appearance & Document Defaults") {
                Text("Theme", style = MaterialTheme.typography.labelMedium, color = Slate500)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { viewModel.updateSettings { it.copy(themeMode = mode) } },
                            label = { Text(mode.label) },
                            modifier = Modifier.testTag("settings_theme_${mode.name}")
                        )
                    }
                }
                HorizontalDivider()
                Text("Default Paper Size", style = MaterialTheme.typography.labelMedium, color = Slate500)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaperSize.entries.forEach { ps ->
                        FilterChip(
                            selected = settings.defaultPaperSize == ps,
                            onClick = { viewModel.updateSettings { it.copy(defaultPaperSize = ps) } },
                            label = { Text(ps.label) }
                        )
                    }
                }
                HorizontalDivider()
                Text("Default Export Format", style = MaterialTheme.typography.labelMedium, color = Slate500)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ExportFormat.entries) { fmt ->
                        FilterChip(
                            selected = settings.defaultExportFormat == fmt,
                            onClick = { viewModel.updateSettings { it.copy(defaultExportFormat = fmt) } },
                            label = { Text(fmt.displayName) }
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Notifications & Career Reminders")
                    Switch(
                        checked = settings.notificationsEnabled,
                        onCheckedChange = { v -> viewModel.updateSettings { it.copy(notificationsEnabled = v) } }
                    )
                }
            }
        }

        // Privacy, Security, Backup & Storage
        item {
            SettingsCard("Privacy, Security & Storage") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Biometric App Lock", fontWeight = FontWeight.SemiBold)
                        Text("Protect personal CVs with fingerprint or face unlock", style = MaterialTheme.typography.bodySmall, color = Slate500)
                    }
                    Switch(
                        checked = settings.biometricLockEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled) {
                                val canAuth = BiometricManager.from(context).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK or BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                                if (canAuth == BiometricManager.BIOMETRIC_SUCCESS) {
                                    viewModel.updateSettings { it.copy(biometricLockEnabled = true) }
                                } else {
                                    Toast.makeText(context, "Biometric/device lock not configured on this device", Toast.LENGTH_LONG).show()
                                }
                            } else {
                                viewModel.updateSettings { it.copy(biometricLockEnabled = false) }
                            }
                        },
                        modifier = Modifier.testTag("settings_biometric_switch")
                    )
                }

                ListItem(
                    headlineContent = { Text("Local Storage Summary") },
                    supportingContent = { Text("${resumes.size} resumes • ${coverLetters.size} cover letters saved offline on device") },
                    leadingContent = { Icon(Icons.Default.Storage, contentDescription = null) }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                pendingBackup = viewModel.exportBackupJsonString()
                                backupCreateLauncher.launch("CVora_Backup_${System.currentTimeMillis()}.json")
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("settings_export_backup")
                    ) {
                        Text("Export Backup")
                    }
                    OutlinedButton(
                        onClick = { backupRestoreLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.weight(1f).testTag("settings_restore_backup")
                    ) {
                        Text("Restore Backup")
                    }
                }

                ListItem(
                    headlineContent = { Text("Cloud Sync & Live AI Status") },
                    supportingContent = { Text("Local-first mode active (no account required). Firebase AI Logic & Cloud Sync are disabled until enabled.") },
                    leadingContent = { Icon(Icons.Default.CloudOff, contentDescription = null, tint = Slate500) }
                )

                Button(
                    onClick = { showDeleteAllDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Rose600),
                    modifier = Modifier.fillMaxWidth().testTag("settings_delete_all_btn")
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete All Personal Data")
                }
            }
        }

        // Fair Monetization & About
        item {
            SettingsCard("CVora Pass & About") {
                ListItem(
                    headlineContent = { Text("Free Forever Core Features", fontWeight = FontWeight.SemiBold) },
                    supportingContent = { Text("Unlimited resumes, editing, and watermark-free PDF, DOCX, JPG, PNG exports are always free.") },
                    leadingContent = { Icon(Icons.Default.Verified, contentDescription = null, tint = Emerald600) }
                )
                ListItem(
                    headlineContent = { Text("Rate CVora") },
                    leadingContent = { Icon(Icons.Default.StarRate, contentDescription = null) },
                    modifier = Modifier.clickable {
                        infoDialogTitle = "Thank You!"
                        infoDialogBody = "Thank you for using CVora! When published on Google Play, tapping Rate opens your store review listing."
                    }
                )
                ListItem(
                    headlineContent = { Text("Share CVora") },
                    leadingContent = { Icon(Icons.Default.Share, contentDescription = null) },
                    modifier = Modifier.clickable {
                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Create standout ATS-friendly resumes and cover letters with CVora!")
                        }, "Share CVora"))
                    }
                )
                ListItem(
                    headlineContent = { Text("Contact Support") },
                    leadingContent = { Icon(Icons.Default.SupportAgent, contentDescription = null) },
                    modifier = Modifier.clickable {
                        val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@cvora.app")).apply {
                            putExtra(Intent.EXTRA_SUBJECT, "CVora Support Request")
                        }
                        runCatching { context.startActivity(mail) }.onFailure {
                            infoDialogTitle = "Support"
                            infoDialogBody = "Email support@cvora.app with your device details or feedback."
                        }
                    }
                )
                ListItem(
                    headlineContent = { Text("Privacy Policy") },
                    leadingContent = { Icon(Icons.Default.PrivacyTip, contentDescription = null) },
                    modifier = Modifier.clickable {
                        infoDialogTitle = "Privacy Policy"
                        infoDialogBody = "CVora is local-first: your resumes, cover letters, photos, and job tracker entries stay stored locally on your device. No mandatory registration is required, personal data is never sold or shared, and you can delete all personal data at any time from Settings."
                    }
                )
                ListItem(
                    headlineContent = { Text("Terms & Conditions") },
                    leadingContent = { Icon(Icons.Default.Gavel, contentDescription = null) },
                    modifier = Modifier.clickable {
                        infoDialogTitle = "Terms & Conditions"
                        infoDialogBody = "CVora provides document design, ATS estimation, and writing examples to assist job seekers. ATS scores are estimates and do not guarantee employment outcomes. You retain full ownership of all resumes and cover letters you create."
                    }
                )
                ListItem(
                    headlineContent = { Text("About CVora") },
                    supportingContent = { Text("Version ${BuildConfig.VERSION_NAME} • Offline-First Resume & CV Studio") },
                    leadingContent = { Icon(Icons.Default.Info, contentDescription = null) }
                )
            }
        }
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text("Delete All Personal Data?") },
            text = { Text("This permanently deletes all resumes, cover letters, folders, and tracked job applications stored on this device. Export a JSON backup first if needed.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAllPersonalData()
                        showDeleteAllDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Rose600)
                ) { Text("Delete Everything") }
            },
            dismissButton = { TextButton(onClick = { showDeleteAllDialog = false }) { Text("Cancel") } }
        )
    }

    infoDialogTitle?.let { title ->
        AlertDialog(
            onDismissRequest = { infoDialogTitle = null },
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = { Text(infoDialogBody) },
            confirmButton = { TextButton(onClick = { infoDialogTitle = null }) { Text("OK") } }
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}
