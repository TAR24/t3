package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.engine.CvExportEngine
import com.example.model.CvDocument
import com.example.model.ExportFormat
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Slate500
import com.example.viewmodel.CvoraViewModel
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExportCvBottomSheet(
    cv: CvDocument,
    defaultFormat: ExportFormat,
    viewModel: CvoraViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedFormat by remember { mutableStateOf(defaultFormat) }
    var fileName by remember {
        mutableStateOf(
            (cv.personalInfo.fullName.ifBlank { cv.title })
                .replace(Regex("[^a-zA-Z0-9_-]+"), "_")
                .trim('_')
                .ifBlank { "CVora_Resume" }
        )
    }
    var imageQuality by remember { mutableIntStateOf(92) }
    var dpiScale by remember { mutableFloatStateOf(2.5f) }
    var pageFilterText by remember { mutableStateOf("") } // blank = all pages
    var isExporting by remember { mutableStateOf(false) }
    var pendingSaveFile by remember { mutableStateOf<File?>(null) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("*/*")
    ) { targetUri ->
        val src = pendingSaveFile
        if (targetUri != null && src != null) {
            runCatching {
                context.contentResolver.openOutputStream(targetUri)?.use { out ->
                    src.inputStream().use { input -> input.copyTo(out) }
                }
            }.onSuccess {
                Toast.makeText(context, "Saved ${src.name} to device", Toast.LENGTH_LONG).show()
            }.onFailure {
                Toast.makeText(context, "Save failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
        pendingSaveFile = null
    }

    fun parsePageSelection(): Set<Int>? {
        if (pageFilterText.isBlank()) return null
        val set = pageFilterText.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it > 0 }
            .toSet()
        return set.ifEmpty { null }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.FileDownload, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Column {
                    Text("Export & Download", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Zero watermarks • Selectable PDF • Editable Word DOCX", style = MaterialTheme.typography.bodySmall, color = Emerald600)
                }
            }

            OutlinedTextField(
                value = fileName,
                onValueChange = { fileName = it },
                label = { Text("Custom File Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("export_filename_input")
            )

            Text("Format", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExportFormat.entries.forEach { fmt ->
                    FilterChip(
                        selected = selectedFormat == fmt,
                        onClick = { selectedFormat = fmt },
                        label = { Text(fmt.displayName) },
                        modifier = Modifier.testTag("export_format_${fmt.extension}")
                    )
                }
            }

            if (selectedFormat == ExportFormat.JPG || selectedFormat == ExportFormat.PNG) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Image Quality ($imageQuality%)", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = imageQuality.toFloat(),
                        onValueChange = { imageQuality = it.toInt() },
                        valueRange = 60f..100f
                    )
                    Text("Resolution (${(dpiScale * 72).toInt()} DPI)", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Standard" to 1.8f, "High" to 2.5f, "Print 300" to 3.5f).forEach { (label, valScale) ->
                            FilterChip(
                                selected = dpiScale == valScale,
                                onClick = { dpiScale = valScale },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = pageFilterText,
                        onValueChange = { pageFilterText = it },
                        label = { Text("Selected Pages (optional, e.g. 1,2)") },
                        placeholder = { Text("Leave blank for all pages") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = Emerald600)
                    Text(
                        text = when (selectedFormat) {
                            ExportFormat.PDF -> "Vector PDF (${cv.customization.paperSize.label}) with embedded fonts, RTL shaping, and searchable text."
                            ExportFormat.DOCX -> "Genuine editable Microsoft Word .docx with styled headings and RTL support."
                            ExportFormat.JPG, ExportFormat.PNG -> "High-resolution page render matching the live document preview."
                            ExportFormat.HTML -> "Responsive print-ready HTML5 web resume."
                            ExportFormat.TXT -> "Clean UTF-8 plain text optimized for ATS portal paste."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                }
            }

            if (isExporting) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        scope.launch {
                            isExporting = true
                            val res = viewModel.exportCvFile(
                                cv = cv,
                                format = selectedFormat,
                                customFileName = fileName,
                                imageQuality = imageQuality,
                                dpiScale = dpiScale,
                                selectedPages = parsePageSelection()
                            )
                            isExporting = false
                            res.onSuccess { file ->
                                pendingSaveFile = file
                                createDocumentLauncher.launch(file.name)
                            }.onFailure {
                                Toast.makeText(context, "Export failed: ${it.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    enabled = !isExporting,
                    modifier = Modifier.weight(1f).height(50.dp).testTag("export_download_button")
                ) {
                    Icon(Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save File")
                }

                FilledTonalButton(
                    onClick = {
                        scope.launch {
                            isExporting = true
                            val res = viewModel.exportCvFile(
                                cv = cv,
                                format = selectedFormat,
                                customFileName = fileName,
                                imageQuality = imageQuality,
                                dpiScale = dpiScale,
                                selectedPages = parsePageSelection()
                            )
                            isExporting = false
                            res.onSuccess { file ->
                                viewModel.shareExportedFile(file, selectedFormat.mimeType)
                            }.onFailure {
                                Toast.makeText(context, "Share failed: ${it.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    enabled = !isExporting,
                    modifier = Modifier.weight(1f).height(50.dp).testTag("export_share_button")
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share")
                }
            }

            OutlinedButton(
                onClick = {
                    scope.launch {
                        isExporting = true
                        val res = viewModel.exportCvFile(cv, ExportFormat.PDF, fileName)
                        isExporting = false
                        res.onSuccess { pdfFile ->
                            CvExportEngine.printPdfFile(context, pdfFile, fileName)
                        }
                    }
                },
                enabled = !isExporting,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("export_print_button")
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Print Document")
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
