package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.CvExportEngine
import com.example.model.CoverLetterTemplateStyle
import com.example.ui.components.parseComposeColor
import com.example.ui.components.resolveComposeFontFamily
import com.example.ui.theme.Slate500
import com.example.viewmodel.CvoraViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoverLetterScreen(
    viewModel: CvoraViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cl by viewModel.activeCoverLetter.collectAsState()
    val resumes by viewModel.activeResumes.collectAsState()

    var showCvPicker by remember { mutableStateOf(false) }
    var showPreviewTab by remember { mutableStateOf(false) }
    var pendingFile by remember { mutableStateOf<File?>(null) }

    val saveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        val src = pendingFile
        if (uri != null && src != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out -> src.inputStream().use { it.copyTo(out) } }
            }.onSuccess {
                Toast.makeText(context, "Saved ${src.name}", Toast.LENGTH_SHORT).show()
            }
        }
        pendingFile = null
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Cover Letter Studio", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showPreviewTab = !showPreviewTab }, modifier = Modifier.testTag("cl_toggle_preview")) {
                        Icon(if (showPreviewTab) Icons.Default.Edit else Icons.Default.Visibility, contentDescription = "Toggle Preview")
                    }
                    IconButton(
                        onClick = {
                            val pdf = CvExportEngine.generateCoverLetterPdf(context, cl, cl.title)
                            pendingFile = pdf
                            saveLauncher.launch(pdf.name)
                        },
                        modifier = Modifier.testTag("cl_export_pdf")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF")
                    }
                    IconButton(
                        onClick = {
                            val docx = CvExportEngine.generateCoverLetterDocx(context, cl, cl.title)
                            pendingFile = docx
                            saveLauncher.launch(docx.name)
                        },
                        modifier = Modifier.testTag("cl_export_docx")
                    ) {
                        Icon(Icons.Default.Description, contentDescription = "Export DOCX")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (showPreviewTab) {
            val isRtl = cl.language == "ar"
            val primary = parseComposeColor(cl.primaryColorHex)
            val secondary = parseComposeColor(cl.secondaryColorHex)
            val font = resolveComposeFontFamily(if (isRtl) "cairo" else cl.fontFamilyId)

            CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(shadowElevation = 6.dp, shape = RoundedCornerShape(8.dp), color = Color.White) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.fillMaxWidth().background(primary).padding(20.dp)) {
                                Text(cl.applicantName.ifBlank { "Your Name" }, fontFamily = font, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(listOf(cl.applicantTitle, cl.applicantEmail, cl.applicantPhone).filter { it.isNotBlank() }.joinToString(" • "), fontFamily = font, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                            }
                            Box(modifier = Modifier.fillMaxWidth().height(4.dp).background(secondary))
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (cl.dateText.isNotBlank()) Text(cl.dateText, fontFamily = font, fontSize = 11.sp, color = Slate500)
                                val recipient = listOf(cl.hiringManagerName, cl.companyName, cl.companyAddress).filter { it.isNotBlank() }.joinToString("\n")
                                if (recipient.isNotBlank()) Text(recipient, fontFamily = font, fontSize = 12.sp, color = Color(0xFF334155))
                                if (cl.jobTitle.isNotBlank()) Text("Re: ${cl.jobTitle}", fontFamily = font, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = primary)
                                listOf(cl.openingParagraph, cl.experienceParagraph, cl.motivationParagraph, cl.skillsParagraph, cl.closingParagraph)
                                    .filter { it.isNotBlank() }
                                    .forEach { para ->
                                        Text(para, fontFamily = font, fontSize = 12.5.sp, lineHeight = 19.sp, color = Color(0xFF1F2937))
                                    }
                                if (cl.signatureName.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(cl.signatureName, fontFamily = font, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = primary)
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val pdf = CvExportEngine.generateCoverLetterPdf(context, cl, cl.title)
                                viewModel.shareExportedFile(pdf, "application/pdf")
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Share PDF") }
                        OutlinedButton(
                            onClick = {
                                val pdf = CvExportEngine.generateCoverLetterPdf(context, cl, cl.title)
                                CvExportEngine.printPdfFile(context, pdf, cl.title)
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Print") }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilledTonalButton(
                    onClick = { showCvPicker = true },
                    modifier = Modifier.fillMaxWidth().testTag("cl_reuse_cv_btn")
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Reuse Info & Match Design from Existing CV")
                }

                Text("Template Style", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CoverLetterTemplateStyle.entries) { style ->
                        FilterChip(
                            selected = cl.templateStyle == style,
                            onClick = { viewModel.updateActiveCoverLetter { it.copy(templateStyle = style) } },
                            label = { Text(style.displayName) }
                        )
                    }
                }

                OutlinedTextField(value = cl.title, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(title = v) } }, label = { Text("Cover Letter Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = cl.applicantName, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(applicantName = v) } }, label = { Text("Your Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cl.applicantEmail, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(applicantEmail = v) } }, label = { Text("Email") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = cl.applicantPhone, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(applicantPhone = v) } }, label = { Text("Phone") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cl.companyName, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(companyName = v) } }, label = { Text("Company Name") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = cl.hiringManagerName, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(hiringManagerName = v) } }, label = { Text("Hiring Manager") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cl.jobTitle, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(jobTitle = v) } }, label = { Text("Target Job Title") }, modifier = Modifier.weight(1.4f), singleLine = true)
                    OutlinedTextField(value = cl.dateText, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(dateText = v) } }, label = { Text("Date") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(value = cl.openingParagraph, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(openingParagraph = v) } }, label = { Text("Opening Paragraph") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cl.experienceParagraph, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(experienceParagraph = v) } }, label = { Text("Relevant Experience") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cl.motivationParagraph, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(motivationParagraph = v) } }, label = { Text("Motivation for This Role") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cl.skillsParagraph, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(skillsParagraph = v) } }, label = { Text("Key Skills Highlight") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cl.closingParagraph, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(closingParagraph = v) } }, label = { Text("Closing Paragraph") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = cl.signatureName, onValueChange = { v -> viewModel.updateActiveCoverLetter { it.copy(signatureName = v) } }, label = { Text("Signature") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
        }
    }

    if (showCvPicker) {
        AlertDialog(
            onDismissRequest = { showCvPicker = false },
            title = { Text("Sync from Saved CV") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (resumes.isEmpty()) {
                        Text("No saved CVs yet. Create one first to sync contact details and styling.")
                    } else {
                        resumes.forEach { cv ->
                            ElevatedCard(onClick = {
                                viewModel.applyCvInfoToActiveCoverLetter(cv)
                                showCvPicker = false
                            }) {
                                ListItem(
                                    headlineContent = { Text(cv.title, fontWeight = FontWeight.SemiBold) },
                                    supportingContent = { Text(cv.personalInfo.fullName.ifBlank { "Draft" }) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCvPicker = false }) { Text("Close") } }
        )
    }
}
