package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.*
import com.example.templates.TemplateCatalog
import com.example.ui.components.CvDocumentPreviewCard
import com.example.ui.components.parseComposeColor
import com.example.ui.theme.Slate500
import com.example.ui.theme.Violet600
import com.example.viewmodel.CvoraViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveEditorAndCustomizeScreen(
    viewModel: CvoraViewModel,
    onBack: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenTemplates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cv by viewModel.activeCv.collectAsState()
    val canUndo by viewModel.canUndo.collectAsState()
    val canRedo by viewModel.canRedo.collectAsState()

    var zoom by remember { mutableFloatStateOf(1f) }
    var fullScreen by remember { mutableStateOf(false) }
    var customizeTab by remember { mutableIntStateOf(0) } // 0: Quick Edit, 1: Colors & Font, 2: Layout & Spacing

    val colorSwatches = listOf(
        "#0F1E3D", "#1E293B", "#134E4A", "#064E3B", "#3B0764",
        "#7C5CFF", "#2563EB", "#0D9488", "#C27D56", "#D97706", "#9F1239", "#18181B"
    )
    val bgSwatches = listOf("#FFFFFF", "#FAF7F2", "#F8FAFC", "#FAFAF9", "#F5F3FF")
    val fontOptions = listOf(
        "inter" to "Inter",
        "plus_jakarta_sans" to "Jakarta Sans",
        "playfair_display" to "Playfair Serif",
        "merriweather" to "Merriweather",
        "roboto" to "Roboto",
        "lato" to "Lato",
        "montserrat" to "Montserrat",
        "jetbrains_mono" to "JetBrains Mono",
        "cairo" to "Cairo (Arabic/Latin)"
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            if (!fullScreen) {
                TopAppBar(
                    title = { Text("Live Studio", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.undoCv() }, enabled = canUndo) {
                            Icon(Icons.Default.Undo, contentDescription = "Undo")
                        }
                        IconButton(onClick = { viewModel.redoCv() }, enabled = canRedo) {
                            Icon(Icons.Default.Redo, contentDescription = "Redo")
                        }
                        IconButton(onClick = { viewModel.duplicateResume(cv) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate document")
                        }
                        IconButton(onClick = { fullScreen = true }, modifier = Modifier.testTag("fullscreen_preview_btn")) {
                            Icon(Icons.Default.Fullscreen, contentDescription = "Full screen preview")
                        }
                        IconButton(onClick = onOpenExport, modifier = Modifier.testTag("live_editor_export_btn")) {
                            Icon(Icons.Default.FileDownload, contentDescription = "Export")
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        if (fullScreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A))
                    .padding(innerPadding)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, _, z, _ ->
                                zoom = (zoom * z).coerceIn(0.6f, 2.8f)
                            }
                        }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CvDocumentPreviewCard(
                        cv = cv,
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .graphicsLayer(scaleX = zoom, scaleY = zoom)
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .navigationBarsPadding(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalIconButton(onClick = { zoom = (zoom - 0.25f).coerceAtLeast(0.6f) }) {
                        Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out")
                    }
                    FilledTonalButton(onClick = { zoom = 1f }) {
                        Text("${(zoom * 100).toInt()}%")
                    }
                    FilledTonalIconButton(onClick = { zoom = (zoom + 0.25f).coerceAtMost(2.8f) }) {
                        Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in")
                    }
                    Button(onClick = { fullScreen = false }) {
                        Icon(Icons.Default.FullscreenExit, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Exit")
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                // Top Live Preview Pane
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.48f)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CvDocumentPreviewCard(
                        cv = cv,
                        modifier = Modifier
                            .fillMaxHeight()
                            .graphicsLayer(scaleX = zoom, scaleY = zoom)
                    )
                    Row(
                        modifier = Modifier.align(Alignment.BottomEnd),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SmallFloatingActionButton(onClick = { zoom = (zoom - 0.15f).coerceAtLeast(0.7f) }) {
                            Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out")
                        }
                        SmallFloatingActionButton(onClick = { zoom = (zoom + 0.15f).coerceAtMost(1.8f) }) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in")
                        }
                    }
                }

                // Bottom Live Controls & Customization
                TabRow(selectedTabIndex = customizeTab) {
                    Tab(selected = customizeTab == 0, onClick = { customizeTab = 0 }, text = { Text("Live Edit") })
                    Tab(selected = customizeTab == 1, onClick = { customizeTab = 1 }, text = { Text("Colors & Font") })
                    Tab(selected = customizeTab == 2, onClick = { customizeTab = 2 }, text = { Text("Layout & Paper") })
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.52f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (customizeTab) {
                        0 -> {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Template: ${TemplateCatalog.findById(cv.templateId).name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                TextButton(onClick = onOpenTemplates) { Text("Switch Template") }
                            }
                            OutlinedTextField(
                                value = cv.personalInfo.fullName,
                                onValueChange = { v -> viewModel.updateActiveCv { it.copy(personalInfo = it.personalInfo.copy(fullName = v)) } },
                                label = { Text("Full Name (updates live)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = cv.personalInfo.professionalTitle,
                                onValueChange = { v -> viewModel.updateActiveCv { it.copy(personalInfo = it.personalInfo.copy(professionalTitle = v)) } },
                                label = { Text("Professional Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = cv.summary,
                                onValueChange = { v -> viewModel.updateActiveCv { it.copy(summary = v) } },
                                label = { Text("Professional Summary") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        1 -> {
                            val cust = cv.customization
                            fun updateCust(block: (CvCustomization) -> CvCustomization) {
                                viewModel.updateActiveCv { it.copy(customization = block(it.customization)) }
                            }
                            var customHex by remember(cust.primaryColorHex) { mutableStateOf(cust.primaryColorHex) }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Primary Color", style = MaterialTheme.typography.labelLarge)
                                TextButton(onClick = { viewModel.resetCustomizationToDefault() }, modifier = Modifier.testTag("reset_customization_btn")) {
                                    Text("Reset Default")
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(colorSwatches) { hex ->
                                    ColorDot(hex = hex, selected = cust.primaryColorHex.equals(hex, true)) {
                                        updateCust { it.copy(primaryColorHex = hex) }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = customHex,
                                    onValueChange = { customHex = it },
                                    label = { Text("Custom Hex (#RRGGBB)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                FilledTonalButton(onClick = {
                                    if (Regex("^#[0-9A-Fa-f]{6}$").matches(customHex.trim())) {
                                        updateCust { it.copy(primaryColorHex = customHex.trim()) }
                                    }
                                }) { Text("Apply") }
                            }

                            Text("Secondary Accent Color", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(colorSwatches) { hex ->
                                    ColorDot(hex = hex, selected = cust.secondaryColorHex.equals(hex, true)) {
                                        updateCust { it.copy(secondaryColorHex = hex) }
                                    }
                                }
                            }

                            Text("Paper Background", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(bgSwatches) { hex ->
                                    ColorDot(hex = hex, selected = cust.backgroundColorHex.equals(hex, true)) {
                                        updateCust { it.copy(backgroundColorHex = hex) }
                                    }
                                }
                            }

                            Text("Font Family", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(fontOptions) { (id, label) ->
                                    FilterChip(
                                        selected = cust.fontFamilyId == id,
                                        onClick = { updateCust { it.copy(fontFamilyId = id) } },
                                        label = { Text(label) }
                                    )
                                }
                            }

                            Text("Font Size Scale (${(cust.fontSizeScale * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium)
                            Slider(value = cust.fontSizeScale, onValueChange = { v -> updateCust { it.copy(fontSizeScale = v) } }, valueRange = 0.8f..1.25f)

                            Text("Line Spacing (${"%.2f".format(cust.lineSpacing)}x)", style = MaterialTheme.typography.labelMedium)
                            Slider(value = cust.lineSpacing, onValueChange = { v -> updateCust { it.copy(lineSpacing = v) } }, valueRange = 1.05f..1.7f)
                        }

                        2 -> {
                            val cust = cv.customization
                            fun updateCust(block: (CvCustomization) -> CvCustomization) {
                                viewModel.updateActiveCv { it.copy(customization = block(it.customization)) }
                            }

                            Text("Paper Size", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PaperSize.entries.forEach { ps ->
                                    FilterChip(
                                        selected = cust.paperSize == ps,
                                        onClick = { updateCust { it.copy(paperSize = ps) } },
                                        label = { Text(ps.label) }
                                    )
                                }
                            }

                            Text("Page Overflow Mode", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PageOverflowMode.entries) { mode ->
                                    FilterChip(
                                        selected = cust.pageOverflowMode == mode,
                                        onClick = { updateCust { it.copy(pageOverflowMode = mode) } },
                                        label = { Text(mode.name.lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }) }
                                    )
                                }
                            }

                            Text("Column Layout", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ColumnLayout.entries) { layout ->
                                    FilterChip(
                                        selected = cust.columnLayout == layout,
                                        onClick = { updateCust { it.copy(columnLayout = layout) } },
                                        label = { Text(layout.name.lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }) }
                                    )
                                }
                            }

                            Text("Header Design", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(HeaderDesign.entries) { h ->
                                    FilterChip(
                                        selected = cust.headerDesign == h,
                                        onClick = { updateCust { it.copy(headerDesign = h) } },
                                        label = { Text(h.name.lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }) }
                                    )
                                }
                            }

                            Text("Section Title Style", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(SectionTitleStyle.entries) { st ->
                                    FilterChip(
                                        selected = cust.sectionTitleStyle == st,
                                        onClick = { updateCust { it.copy(sectionTitleStyle = st) } },
                                        label = { Text(st.name.lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }) }
                                    )
                                }
                            }

                            Text("Page Border & Dividers", style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PageBorderStyle.entries) { pb ->
                                    FilterChip(
                                        selected = cust.pageBorderStyle == pb,
                                        onClick = { updateCust { it.copy(pageBorderStyle = pb) } },
                                        label = { Text(pb.name.lowercase().replace("_", " ").replaceFirstChar { it.uppercase() }) }
                                    )
                                }
                            }

                            Text("Page Margins (${cust.pageMarginPt.toInt()} pt)", style = MaterialTheme.typography.labelMedium)
                            Slider(value = cust.pageMarginPt, onValueChange = { v -> updateCust { it.copy(pageMarginPt = v) } }, valueRange = 16f..48f)

                            Text("Section Spacing (${cust.sectionSpacing.toInt()} pt)", style = MaterialTheme.typography.labelMedium)
                            Slider(value = cust.sectionSpacing, onValueChange = { v -> updateCust { it.copy(sectionSpacing = v) } }, valueRange = 6f..24f)

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Show Profile Photo", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = cust.showPhoto, onCheckedChange = { v -> updateCust { it.copy(showPhoto = v) } })
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Automatic Page Numbers", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = cust.showPageNumbers, onCheckedChange = { v -> updateCust { it.copy(showPageNumbers = v) } })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorDot(hex: String, selected: Boolean, onClick: () -> Unit) {
    val color = parseComposeColor(hex)
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) Violet600 else Color(0xFFCBD5E1),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
    )
}
