package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.LocalAppStrings
import com.example.model.CoverLetterDocument
import com.example.model.CvDocument
import com.example.model.DocumentFolder
import com.example.ui.components.CvDocumentPreviewCard
import com.example.ui.theme.Amber600
import com.example.ui.theme.Slate500
import com.example.viewmodel.CvoraViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class DocsTab(val label: String) {
    RESUMES("Resumes"),
    COVER_LETTERS("Cover Letters"),
    TRASH("Trash")
}

private enum class DocsSort(val label: String) {
    MODIFIED_DESC("Recent First"),
    NAME_ASC("Name A–Z")
}

@Composable
fun MyDocumentsScreen(
    viewModel: CvoraViewModel,
    onOpenCv: (CvDocument) -> Unit,
    onOpenCoverLetter: (CoverLetterDocument) -> Unit,
    onCreateNewCv: () -> Unit,
    onCreateNewCoverLetter: () -> Unit,
    onImportCv: () -> Unit,
    onExportCv: (CvDocument) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

    val activeResumes by viewModel.activeResumes.collectAsState()
    val trashedResumes by viewModel.trashedResumes.collectAsState()
    val activeCoverLetters by viewModel.activeCoverLetters.collectAsState()
    val trashedCoverLetters by viewModel.trashedCoverLetters.collectAsState()
    val folders by viewModel.folders.collectAsState()

    var currentTab by remember { mutableStateOf(DocsTab.RESUMES) }
    var searchQuery by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(DocsSort.MODIFIED_DESC) }
    var selectedFolderId by remember { mutableStateOf<String?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }

    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var renameTargetCv by remember { mutableStateOf<CvDocument?>(null) }
    var folderAssignCv by remember { mutableStateOf<CvDocument?>(null) }
    var pendingBackupJson by remember { mutableStateOf<String?>(null) }

    val backupExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingBackupJson
        if (uri != null && json != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
            }.onSuccess {
                Toast.makeText(context, "Backup exported successfully", Toast.LENGTH_SHORT).show()
            }
        }
        pendingBackupJson = null
    }

    val backupRestoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (json.isNotBlank()) viewModel.restoreBackupFromJson(json)
        }
    }

    val filteredResumes = remember(activeResumes, searchQuery, sortMode, selectedFolderId, favoritesOnly) {
        activeResumes
            .filter { cv ->
                val q = searchQuery.trim().lowercase()
                val textOk = q.isBlank() || cv.title.lowercase().contains(q) || cv.personalInfo.fullName.lowercase().contains(q)
                val folderOk = selectedFolderId == null || cv.folderId == selectedFolderId
                val favOk = !favoritesOnly || cv.isFavorite
                textOk && folderOk && favOk
            }
            .let { list ->
                if (sortMode == DocsSort.NAME_ASC) list.sortedBy { it.title.lowercase() }
                else list.sortedByDescending { it.updatedAt }
            }
    }

    val filteredCoverLetters = remember(activeCoverLetters, searchQuery, sortMode, favoritesOnly) {
        activeCoverLetters
            .filter { cl ->
                val q = searchQuery.trim().lowercase()
                val textOk = q.isBlank() || cl.title.lowercase().contains(q) || cl.companyName.lowercase().contains(q)
                val favOk = !favoritesOnly || cl.isFavorite
                textOk && favOk
            }
            .let { list ->
                if (sortMode == DocsSort.NAME_ASC) list.sortedBy { it.title.lowercase() }
                else list.sortedByDescending { it.updatedAt }
            }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(strings.navDocuments, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onImportCv, modifier = Modifier.testTag("docs_import_btn")) {
                        Icon(Icons.Default.UploadFile, contentDescription = "Import CV")
                    }
                    IconButton(
                        onClick = {
                            scope.launch {
                                pendingBackupJson = viewModel.exportBackupJsonString()
                                backupExportLauncher.launch("CVora_Backup_${System.currentTimeMillis()}.json")
                            }
                        },
                        modifier = Modifier.testTag("docs_backup_btn")
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = "Export backup")
                    }
                    IconButton(onClick = { backupRestoreLauncher.launch(arrayOf("application/json", "*/*")) }, modifier = Modifier.testTag("docs_restore_btn")) {
                        Icon(Icons.Default.Restore, contentDescription = "Restore backup")
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchDocuments) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("docs_search_input")
            )

            TabRow(selectedTabIndex = DocsTab.entries.indexOf(currentTab)) {
                DocsTab.entries.forEach { tab ->
                    val count = when (tab) {
                        DocsTab.RESUMES -> activeResumes.size
                        DocsTab.COVER_LETTERS -> activeCoverLetters.size
                        DocsTab.TRASH -> trashedResumes.size + trashedCoverLetters.size
                    }
                    Tab(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        text = { Text("${tab.label} ($count)", maxLines = 1) }
                    )
                }
            }
        }

        if (currentTab != DocsTab.TRASH) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = { favoritesOnly = !favoritesOnly },
                        label = { Text("Favorites") },
                        leadingIcon = { Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
                item {
                    AssistChip(
                        onClick = {
                            sortMode = if (sortMode == DocsSort.MODIFIED_DESC) DocsSort.NAME_ASC else DocsSort.MODIFIED_DESC
                        },
                        label = { Text(sortMode.label) },
                        leadingIcon = { Icon(Icons.Default.Sort, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
                if (currentTab == DocsTab.RESUMES) {
                    item {
                        FilterChip(
                            selected = selectedFolderId == null,
                            onClick = { selectedFolderId = null },
                            label = { Text("All Folders") }
                        )
                    }
                    items(folders, key = { it.id }) { folder ->
                        FilterChip(
                            selected = selectedFolderId == folder.id,
                            onClick = { selectedFolderId = if (selectedFolderId == folder.id) null else folder.id },
                            label = { Text(folder.name) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { showCreateFolderDialog = true },
                            label = { Text("+ Folder") }
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (currentTab) {
                DocsTab.RESUMES -> {
                    if (filteredResumes.isEmpty()) {
                        item {
                            EmptyDocsCard(
                                title = "No resumes match",
                                subtitle = "Create a new resume or import an existing PDF, DOCX, or image.",
                                actionLabel = strings.createNewCv,
                                onAction = onCreateNewCv
                            )
                        }
                    } else {
                        items(filteredResumes, key = { it.id }) { cv ->
                            ResumeDocumentCard(
                                cv = cv,
                                folderName = folders.firstOrNull { it.id == cv.folderId }?.name,
                                onOpen = { onOpenCv(cv) },
                                onExport = { onExportCv(cv) },
                                onDuplicate = { viewModel.duplicateResume(cv) },
                                onRename = { renameTargetCv = cv },
                                onToggleFavorite = { viewModel.toggleFavoriteResume(cv) },
                                onAssignFolder = { folderAssignCv = cv },
                                onTrash = { viewModel.moveResumeToTrash(cv) }
                            )
                        }
                    }
                }

                DocsTab.COVER_LETTERS -> {
                    item {
                        Button(onClick = onCreateNewCoverLetter, modifier = Modifier.fillMaxWidth().testTag("new_cover_letter_btn")) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Create Cover Letter")
                        }
                    }
                    items(filteredCoverLetters, key = { it.id }) { cl ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth().clickable { onOpenCoverLetter(cl) }) {
                            ListItem(
                                headlineContent = { Text(cl.title, fontWeight = FontWeight.Bold) },
                                supportingContent = {
                                    Text(listOf(cl.companyName, cl.jobTitle).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "Draft cover letter" })
                                },
                                trailingContent = {
                                    Row {
                                        IconButton(onClick = { viewModel.moveCoverLetterToTrash(cl) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Move to trash")
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

                DocsTab.TRASH -> {
                    if (trashedResumes.isEmpty() && trashedCoverLetters.isEmpty()) {
                        item {
                            EmptyDocsCard(
                                title = "Trash is empty",
                                subtitle = "Deleted resumes and cover letters appear here so you can restore them anytime.",
                                actionLabel = "Back to Resumes",
                                onAction = { currentTab = DocsTab.RESUMES }
                            )
                        }
                    }
                    items(trashedResumes, key = { "tr_${it.id}" }) { cv ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            ListItem(
                                headlineContent = { Text(cv.title, fontWeight = FontWeight.SemiBold) },
                                supportingContent = { Text("Deleted Resume") },
                                trailingContent = {
                                    Row {
                                        TextButton(onClick = { viewModel.restoreResume(cv) }) { Text("Restore") }
                                        IconButton(onClick = { viewModel.deleteResumeForever(cv.id) }) {
                                            Icon(Icons.Default.DeleteForever, contentDescription = "Delete permanently")
                                        }
                                    }
                                }
                            )
                        }
                    }
                    items(trashedCoverLetters, key = { "tcl_${it.id}" }) { cl ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            ListItem(
                                headlineContent = { Text(cl.title, fontWeight = FontWeight.SemiBold) },
                                supportingContent = { Text("Deleted Cover Letter") },
                                trailingContent = {
                                    Row {
                                        TextButton(onClick = { viewModel.restoreCoverLetter(cl) }) { Text("Restore") }
                                        IconButton(onClick = { viewModel.deleteCoverLetterForever(cl.id) }) {
                                            Icon(Icons.Default.DeleteForever, contentDescription = "Delete permanently")
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateFolderDialog) {
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            title = { Text("New Folder") },
            text = {
                OutlinedTextField(value = folderName, onValueChange = { folderName = it }, label = { Text("Folder Name") }, singleLine = true)
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.createFolder(folderName)
                    showCreateFolderDialog = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreateFolderDialog = false }) { Text("Cancel") } }
        )
    }

    renameTargetCv?.let { target ->
        var newName by remember(target.id) { mutableStateOf(target.title) }
        AlertDialog(
            onDismissRequest = { renameTargetCv = null },
            title = { Text("Rename Resume") },
            text = { OutlinedTextField(value = newName, onValueChange = { newName = it }, singleLine = true) },
            confirmButton = {
                Button(onClick = {
                    viewModel.renameResume(target, newName)
                    renameTargetCv = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { renameTargetCv = null }) { Text("Cancel") } }
        )
    }

    folderAssignCv?.let { target ->
        AlertDialog(
            onDismissRequest = { folderAssignCv = null },
            title = { Text("Move to Folder") },
            text = {
                Column {
                    ListItem(
                        headlineContent = { Text("No Folder") },
                        modifier = Modifier.clickable {
                            viewModel.assignResumeFolder(target, null)
                            folderAssignCv = null
                        }
                    )
                    folders.forEach { f ->
                        ListItem(
                            headlineContent = { Text(f.name) },
                            modifier = Modifier.clickable {
                                viewModel.assignResumeFolder(target, f.id)
                                folderAssignCv = null
                            }
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { folderAssignCv = null }) { Text("Close") } }
        )
    }
}

@Composable
private fun ResumeDocumentCard(
    cv: CvDocument,
    folderName: String?,
    onOpen: () -> Unit,
    onExport: () -> Unit,
    onDuplicate: () -> Unit,
    onRename: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAssignFolder: () -> Unit,
    onTrash: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val dateLabel = remember(cv.updatedAt) {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(cv.updatedAt))
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            CvDocumentPreviewCard(cv = cv, isMiniature = true, elevation = 2.dp, modifier = Modifier.width(74.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(cv.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (cv.isFavorite) Icon(Icons.Default.Star, contentDescription = "Favorite", tint = Amber600, modifier = Modifier.size(16.dp))
                }
                Text(cv.personalInfo.fullName.ifBlank { "No name yet" }, style = MaterialTheme.typography.bodySmall, color = Slate500, maxLines = 1)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Edited $dateLabel", style = MaterialTheme.typography.labelSmall, color = Slate500)
                    if (folderName != null) {
                        AssistChip(onClick = onAssignFolder, label = { Text(folderName, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilledTonalButton(onClick = onOpen, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp), modifier = Modifier.height(34.dp)) {
                        Text("Edit", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(onClick = onExport, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp), modifier = Modifier.height(34.dp)) {
                        Text("Export", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More options")
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(text = { Text(if (cv.isFavorite) "Remove Favorite" else "Mark Favorite") }, onClick = { menuExpanded = false; onToggleFavorite() })
                    DropdownMenuItem(text = { Text("Rename") }, onClick = { menuExpanded = false; onRename() })
                    DropdownMenuItem(text = { Text("Duplicate") }, onClick = { menuExpanded = false; onDuplicate() })
                    DropdownMenuItem(text = { Text("Move to Folder") }, onClick = { menuExpanded = false; onAssignFolder() })
                    DropdownMenuItem(text = { Text("Move to Trash") }, onClick = { menuExpanded = false; onTrash() })
                }
            }
        }
    }
}

@Composable
private fun EmptyDocsCard(title: String, subtitle: String, actionLabel: String, onAction: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(
                painter = painterResource(id = R.drawable.img_cvora_empty_docs_1796922995092),
                contentDescription = null,
                modifier = Modifier.size(110.dp).clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Slate500)
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}
