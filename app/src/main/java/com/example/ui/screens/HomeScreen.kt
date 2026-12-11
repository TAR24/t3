package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.LocalAppStrings
import com.example.model.CvDocument
import com.example.templates.ProfessionExamples
import com.example.ui.components.CvDocumentPreviewCard
import com.example.ui.theme.*

@Composable
fun SplashScreenOverlay(visible: Boolean) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Navy950, Navy900, Color(0xFF1A1446))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Navy800,
                    shadowElevation = 16.dp,
                    modifier = Modifier.size(92.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_cvora_foreground_src_1796922978911),
                        contentDescription = "CVora Logo",
                        contentScale = ContentScale.Crop
                    )
                }
                Text(
                    text = "CVora",
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Professional Resume & CV Studio",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Violet400
                )
                Spacer(Modifier.height(12.dp))
                CircularProgressIndicator(
                    color = Violet400,
                    trackColor = Color.White.copy(alpha = 0.15f),
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun HomeDashboardScreen(
    recentResumes: List<CvDocument>,
    onCreateNewCv: () -> Unit,
    onOpenDocuments: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenCoverLetters: () -> Unit,
    onOpenImportCv: () -> Unit,
    onOpenAtsChecker: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenCareerTools: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCv: (CvDocument) -> Unit,
    onLoadProfessionExample: (com.example.templates.ProfessionExample) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val tips = remember {
        listOf(
            "Lead with impact metrics" to "Quantify results using percentages, revenue, or time saved instead of listing duties.",
            "Keep ATS formatting clean" to "Avoid putting email or phone numbers inside decorative graphics or text boxes.",
            "Tailor for every application" to "Match 6–10 exact skills and terms from the job description in your summary.",
            "Right-size your length" to "Use One-Page Compact for <7 years experience; Multi-Page for senior or academic CVs."
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top Header + Brand Mark
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_cvora_foreground_src_1796922978911),
                        contentDescription = "CVora logo",
                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column {
                        Text("CVora", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Resume & CV Studio", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("home_settings_button")
                ) {
                    Icon(Icons.Default.Settings, contentDescription = strings.settings)
                }
            }
        }

        // Hero Welcome Card
        item {
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Navy900)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_cvora_hero_1796922993835),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.42f,
                    modifier = Modifier.matchParentSize()
                )
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = Violet500.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(99.dp)
                    ) {
                        Text(
                            text = strings.offlineNotice,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = strings.welcomeTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.welcomeSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Button(
                        onClick = onCreateNewCv,
                        colors = ButtonDefaults.buttonColors(containerColor = Violet500, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("home_create_cv_button")
                    ) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.createNewCv, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Core Studio Tools Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Workspace", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                val tools = listOf(
                    DashboardAction(strings.myResumes, "${recentResumes.size} saved", Icons.Default.FolderCopy, Navy900, "dash_my_resumes", onOpenDocuments),
                    DashboardAction(strings.proTemplates, "54 designs", Icons.Default.AutoAwesomeMosaic, Violet600, "dash_templates", onOpenTemplates),
                    DashboardAction(strings.coverLetterBuilder, "Matching sets", Icons.Default.MarkEmailRead, Emerald600, "dash_cover_letter", onOpenCoverLetters),
                    DashboardAction(strings.importExistingCv, "PDF, DOCX, OCR", Icons.Default.UploadFile, Sky600, "dash_import_cv", onOpenImportCv),
                    DashboardAction(strings.atsChecker, "Score 0–100", Icons.Default.FactCheck, Amber600, "dash_ats", onOpenAtsChecker),
                    DashboardAction(strings.aiAssistant, "Writing helper", Icons.Default.AutoFixHigh, Violet500, "dash_ai", onOpenAiAssistant),
                    DashboardAction(strings.careerTools, "Jobs, Emails, QR", Icons.Default.WorkOutline, Navy700, "dash_career_tools", onOpenCareerTools),
                    DashboardAction(strings.settings, "Theme & RTL", Icons.Default.Tune, Slate700, "dash_settings", onOpenSettings)
                )
                tools.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { action ->
                            DashboardTile(action = action, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Recently Edited Documents
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.recentDocuments, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onOpenDocuments) { Text("View all") }
                }

                if (recentResumes.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_cvora_empty_docs_1796922995092),
                                contentDescription = "No documents yet",
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("No resumes yet", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Start from scratch, import a PDF/DOCX, or pick one of 20 career examples below.", style = MaterialTheme.typography.bodySmall, color = Slate500)
                            }
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recentResumes.take(8), key = { it.id }) { cv ->
                            Card(
                                modifier = Modifier
                                    .width(156.dp)
                                    .clickable { onOpenCv(cv) }
                                    .testTag("recent_cv_${cv.id}"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CvDocumentPreviewCard(
                                        cv = cv,
                                        isMiniature = true,
                                        elevation = 1.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = cv.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = cv.personalInfo.professionalTitle.ifBlank { "Resume Draft" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate500,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 20 Profession-Based Quick Examples
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text("Profession Examples (20 Careers)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Load an editable industry sample to customize with your own details", style = MaterialTheme.typography.bodySmall, color = Slate500)
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ProfessionExamples.all, key = { it.id }) { ex ->
                        ElevatedCard(
                            modifier = Modifier
                                .width(190.dp)
                                .clickable { onLoadProfessionExample(ex) }
                                .testTag("profession_example_${ex.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                AssistChip(
                                    onClick = { onLoadProfessionExample(ex) },
                                    label = { Text(ex.industryTag, style = MaterialTheme.typography.labelSmall) }
                                )
                                Text(ex.professionTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Use Sample", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Career Tips
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.careerTips, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                tips.forEach { (title, body) ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier.size(34.dp).clip(CircleShape).background(Violet100),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Violet600, modifier = Modifier.size(18.dp))
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(body, style = MaterialTheme.typography.bodySmall, color = Slate500)
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class DashboardAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
private fun DashboardTile(action: DashboardAction, modifier: Modifier = Modifier) {
    ElevatedCard(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = action.onClick)
            .testTag(action.tag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(action.tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(action.icon, contentDescription = null, tint = action.tint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(action.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(action.subtitle, style = MaterialTheme.typography.labelSmall, color = Slate500, maxLines = 1)
            }
        }
    }
}
