package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.engine.QrCodeGenerator
import com.example.model.JobApplicationItem
import com.example.model.JobApplicationStatus
import com.example.ui.theme.*
import com.example.viewmodel.CvoraViewModel
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportCvScreen(
    viewModel: CvoraViewModel,
    onBack: () -> Unit,
    onSavedToBuilder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val importResult by viewModel.importState.collectAsState()
    val isLoading by viewModel.importLoading.collectAsState()

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri)
            viewModel.importCvFromUri(uri, mime)
        }
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            viewModel.importCvFromUri(uri, "image/jpeg")
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Import Existing CV", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Supported Formats: PDF, DOCX, TXT, or Image (OCR)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "CVora extracts text locally on your device. Note: complex multi-column PDFs or low-contrast scans may require quick manual review below before saving.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    docPicker.launch(
                                        arrayOf(
                                            "application/pdf",
                                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                            "text/plain",
                                            "*/*"
                                        )
                                    )
                                },
                                modifier = Modifier.weight(1f).testTag("import_document_btn")
                            ) {
                                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("PDF / DOCX / TXT")
                            }
                            OutlinedButton(
                                onClick = {
                                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.weight(1f).testTag("import_image_ocr_btn")
                            ) {
                                Icon(Icons.Default.DocumentScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Scan Image")
                            }
                        }
                        if (isLoading) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }

            importResult?.let { res ->
                item {
                    var draftCv by remember(res) { mutableStateOf(res.parsedCv) }
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(color = Amber100, shape = RoundedCornerShape(10.dp)) {
                                Text(res.extractionNotes, style = MaterialTheme.typography.bodySmall, color = Amber600, modifier = Modifier.padding(10.dp))
                            }
                            Text("Review & Correct Extracted Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = draftCv.personalInfo.fullName,
                                onValueChange = { v -> draftCv = draftCv.copy(personalInfo = draftCv.personalInfo.copy(fullName = v)) },
                                label = { Text("Full Name") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = draftCv.personalInfo.professionalTitle,
                                onValueChange = { v -> draftCv = draftCv.copy(personalInfo = draftCv.personalInfo.copy(professionalTitle = v)) },
                                label = { Text("Professional Title") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = draftCv.personalInfo.email,
                                    onValueChange = { v -> draftCv = draftCv.copy(personalInfo = draftCv.personalInfo.copy(email = v)) },
                                    label = { Text("Email") },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = draftCv.personalInfo.phone,
                                    onValueChange = { v -> draftCv = draftCv.copy(personalInfo = draftCv.personalInfo.copy(phone = v)) },
                                    label = { Text("Phone") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = draftCv.summary,
                                onValueChange = { v -> draftCv = draftCv.copy(summary = v) },
                                label = { Text("Extracted Summary") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Extracted ${draftCv.skills.size} skills, ${draftCv.workExperience.size} experience block(s), ${draftCv.education.size} education block(s).", style = MaterialTheme.typography.bodySmall, color = Slate500)
                            Button(
                                onClick = {
                                    viewModel.confirmImportedCv(draftCv)
                                    onSavedToBuilder()
                                },
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("import_confirm_save_btn")
                            ) {
                                Text("Save & Open in CV Builder")
                            }
                        }
                    }
                }
            }
        }
    }
}

private enum class CareerTab(val label: String) {
    JOB_TRACKER("Job Tracker"),
    EMAIL_TEMPLATES("Emails & Letters"),
    INTERVIEW("Interview Prep"),
    QR_PORTFOLIO("QR & Portfolio")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareerToolsScreen(
    viewModel: CvoraViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeCv by viewModel.activeCv.collectAsState()
    val jobs by viewModel.jobApplications.collectAsState()

    var currentTab by remember { mutableStateOf(CareerTab.JOB_TRACKER) }
    var showAddJobDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Career Studio Tools", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            ScrollableTabRow(selectedTabIndex = CareerTab.entries.indexOf(currentTab), edgePadding = 12.dp) {
                CareerTab.entries.forEach { tab ->
                    Tab(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        text = { Text(tab.label) },
                        modifier = Modifier.testTag("career_tab_${tab.name}")
                    )
                }
            }

            when (currentTab) {
                CareerTab.JOB_TRACKER -> {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Button(onClick = { showAddJobDialog = true }, modifier = Modifier.fillMaxWidth().testTag("add_job_tracker_btn")) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Log Job Application")
                            }
                        }
                        if (jobs.isEmpty()) {
                            item {
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                    Text("Track where you applied, interview stages, and follow-up notes offline.", modifier = Modifier.padding(16.dp), color = Slate500)
                                }
                            }
                        }
                        items(jobs, key = { it.id }) { job ->
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(job.roleTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text("${job.company} • ${job.appliedDate.ifBlank { "Today" }}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                                        }
                                        IconButton(onClick = { viewModel.deleteJobApplication(job.id) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete job")
                                        }
                                    }
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(JobApplicationStatus.entries) { st ->
                                            FilterChip(
                                                selected = job.status == st,
                                                onClick = { viewModel.saveJobApplication(job.copy(status = st)) },
                                                label = { Text(st.label) }
                                            )
                                        }
                                    }
                                    if (job.notes.isNotBlank()) Text(job.notes, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                CareerTab.EMAIL_TEMPLATES -> {
                    val userName = activeCv.personalInfo.fullName.ifBlank { "[Your Name]" }
                    val userRole = activeCv.personalInfo.professionalTitle.ifBlank { "[Target Role]" }
                    val templates = remember(userName, userRole) {
                        listOf(
                            "Job Application Email" to "Subject: Application for $userRole – $userName\n\nDear Hiring Team,\n\nPlease find attached my resume for the $userRole position. With hands-on experience aligned to your requirements, I would welcome the opportunity to discuss how I can contribute.\n\nBest regards,\n$userName",
                            "Interview Follow-Up Email" to "Subject: Thank you – $userRole Interview\n\nDear [Interviewer Name],\n\nThank you for taking the time to speak with me today about the $userRole role. I enjoyed learning more about the team's priorities and remain very excited about the opportunity.\n\nWarm regards,\n$userName",
                            "Reference Request Letter" to "Subject: Reference Request – $userName\n\nDear [Manager/Professor Name],\n\nI am currently applying for $userRole opportunities and would be honored if you could serve as a professional reference speaking to our work together.\n\nThank you for your support,\n$userName",
                            "Resignation Letter" to "Dear [Manager Name],\n\nPlease accept this letter as formal notification of my resignation from my position, with my final working day on [Last Date]. Thank you for the support and opportunities during my time here.\n\nSincerely,\n$userName"
                        )
                    }
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(templates) { (title, body) ->
                            var editable by remember(body) { mutableStateOf(body) }
                            ElevatedCard {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    OutlinedTextField(value = editable, onValueChange = { editable = it }, minLines = 5, modifier = Modifier.fillMaxWidth())
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText(title, editable))
                                            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                        }, modifier = Modifier.weight(1f)) {
                                            Text("Copy")
                                        }
                                        Button(onClick = {
                                            context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, title)
                                                putExtra(Intent.EXTRA_TEXT, editable)
                                            }, "Send Email"))
                                        }, modifier = Modifier.weight(1f)) {
                                            Text("Send / Share")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                CareerTab.INTERVIEW -> {
                    val qa = remember {
                        listOf(
                            "Tell me about yourself" to "Use Present → Past → Future: summarize your current role & top achievement, connect relevant past background, and explain why this role excites you.",
                            "What is your greatest achievement?" to "Use STAR (Situation, Task, Action, Result) and anchor with a specific number, timeline, or customer outcome.",
                            "Why do you want to work here?" to "Reference a concrete product, mission, or technical challenge the company solves and map it directly to your strengths.",
                            "Describe a difficult challenge or conflict" to "Focus 80% on your constructive action, active listening, and measurable resolution — never blame teammates.",
                            "Questions to ask the interviewer" to "Ask: 'What would success look like in the first 90 days?' or 'What is the biggest priority for the team this quarter?'"
                        )
                    }
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(qa) { (q, a) ->
                            ElevatedCard {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(q, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Navy900)
                                    Text(a, style = MaterialTheme.typography.bodySmall, color = Slate500)
                                }
                            }
                        }
                    }
                }

                CareerTab.QR_PORTFOLIO -> {
                    var linkInput by remember(activeCv) {
                        mutableStateOf(
                            activeCv.personalInfo.portfolio.ifBlank {
                                activeCv.personalInfo.linkedIn.ifBlank {
                                    val slug = activeCv.personalInfo.fullName.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifBlank { "your-name" }
                                    "https://portfolio.cvora.app/$slug"
                                }
                            }
                        )
                    }
                    val qrBitmap = remember(linkInput) { QrCodeGenerator.generateQrBitmap(linkInput, 512) }

                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        item {
                            ElevatedCard {
                                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Portfolio & LinkedIn QR Studio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    OutlinedTextField(
                                        value = linkInput,
                                        onValueChange = { linkInput = it },
                                        label = { Text("Portfolio or LinkedIn URL") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("qr_url_input")
                                    )
                                    if (qrBitmap != null) {
                                        Surface(shadowElevation = 4.dp, shape = RoundedCornerShape(16.dp), color = androidx.compose.ui.graphics.Color.White) {
                                            Image(
                                                bitmap = qrBitmap.asImageBitmap(),
                                                contentDescription = "Generated QR code for portfolio",
                                                modifier = Modifier.size(210.dp).padding(12.dp)
                                            )
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = {
                                                    viewModel.updateActiveCv { it.copy(personalInfo = it.personalInfo.copy(portfolio = linkInput)) }
                                                    viewModel.showStatus("Saved portfolio link to CV")
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Save to CV") }
                                            Button(
                                                onClick = {
                                                    val f = File(context.cacheDir, "cvora_qr.png")
                                                    FileOutputStream(f).use { qrBitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                                                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
                                                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                                        type = "image/png"
                                                        putExtra(Intent.EXTRA_STREAM, uri)
                                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                    }, "Share QR Code"))
                                                },
                                                modifier = Modifier.weight(1f).testTag("share_qr_btn")
                                            ) { Text("Share QR") }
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

    if (showAddJobDialog) {
        var company by remember { mutableStateOf("") }
        var role by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddJobDialog = false },
            title = { Text("Track Job Application") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company") }, singleLine = true)
                    OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role Title") }, singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes / Link") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (company.isNotBlank() && role.isNotBlank()) {
                        viewModel.saveJobApplication(JobApplicationItem(company = company.trim(), roleTitle = role.trim(), notes = notes.trim()))
                        showAddJobDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddJobDialog = false }) { Text("Cancel") } }
        )
    }
}
