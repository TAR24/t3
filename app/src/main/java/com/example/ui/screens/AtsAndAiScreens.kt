package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiActionType
import com.example.ai.WritingTone
import com.example.localization.SUPPORTED_LANGUAGES
import com.example.model.SkillItem
import com.example.ui.theme.*
import com.example.viewmodel.CvoraViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AtsCheckerScreen(
    viewModel: CvoraViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCv by viewModel.activeCv.collectAsState()
    val atsResult by viewModel.atsResult.collectAsState()
    var jobDescription by remember { mutableStateOf("") }

    LaunchedEffect(activeCv) {
        viewModel.runAtsAnalysis(activeCv, jobDescription)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("ATS Resume Checker", fontWeight = FontWeight.Bold) },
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
                val res = atsResult
                val score = res?.score ?: 0
                val scoreColor = when {
                    score >= 80 -> Emerald600
                    score >= 55 -> Amber600
                    else -> Rose600
                }
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp)) {
                            CircularProgressIndicator(
                                progress = { score / 100f },
                                strokeWidth = 8.dp,
                                color = scoreColor,
                                trackColor = Slate200,
                                modifier = Modifier.fillMaxSize()
                            )
                            Text("$score", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = scoreColor)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Analyzing: ${activeCv.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Word Count: ${res?.wordCount ?: 0} words", style = MaterialTheme.typography.bodySmall, color = Slate500)
                            Text(
                                text = when {
                                    score >= 80 -> "Strong ATS readability & structure"
                                    score >= 55 -> "Good base — apply recommendations below"
                                    else -> "Needs structural & keyword improvements"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = scoreColor
                            )
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Compare with Job Description", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = jobDescription,
                            onValueChange = { jobDescription = it },
                            label = { Text("Paste target job posting here...") },
                            minLines = 4,
                            modifier = Modifier.fillMaxWidth().testTag("ats_jd_input")
                        )
                        Button(
                            onClick = { viewModel.runAtsAnalysis(activeCv, jobDescription) },
                            modifier = Modifier.fillMaxWidth().testTag("ats_analyze_btn")
                        ) {
                            Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Analyze ATS & Keyword Match")
                        }
                    }
                }
            }

            atsResult?.let { res ->
                if (res.matchedKeywords.isNotEmpty() || res.missingKeywords.isNotEmpty()) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (res.matchedKeywords.isNotEmpty()) {
                                    Text("Matched Keywords (${res.matchedKeywords.size})", style = MaterialTheme.typography.labelLarge, color = Emerald600)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        res.matchedKeywords.forEach { kw ->
                                            AssistChip(onClick = {}, label = { Text(kw) })
                                        }
                                    }
                                }
                                if (res.missingKeywords.isNotEmpty()) {
                                    Text("Missing Keywords (${res.missingKeywords.size})", style = MaterialTheme.typography.labelLarge, color = Amber600)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        res.missingKeywords.forEach { kw ->
                                            AssistChip(onClick = {}, label = { Text(kw) })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                items(res.issues) { issue ->
                    val badgeColor = when (issue.severity) {
                        "Critical" -> Rose600
                        "Warning" -> Amber600
                        else -> Emerald600
                    }
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(color = badgeColor.copy(alpha = 0.14f), shape = RoundedCornerShape(99.dp)) {
                                    Text(issue.severity, color = badgeColor, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                }
                                Text(issue.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Text(issue.explanation, style = MaterialTheme.typography.bodySmall, color = Slate500)
                            Text("Action: ${issue.recommendation}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))) {
                        Text(
                            text = res.disclaimer,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiAssistantScreen(
    viewModel: CvoraViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCv by viewModel.activeCv.collectAsState()
    val aiResponse by viewModel.aiResponse.collectAsState()
    val aiLoading by viewModel.aiLoading.collectAsState()

    var selectedAction by remember { mutableStateOf(AiActionType.GENERATE_SUMMARY) }
    var inputText by remember(activeCv.summary) { mutableStateOf(activeCv.summary) }
    var jobDescription by remember { mutableStateOf("") }
    var selectedTone by remember { mutableStateOf(WritingTone.EXECUTIVE) }
    var targetLanguage by remember { mutableStateOf("en") }
    var editableOutput by remember(aiResponse) { mutableStateOf(aiResponse?.generatedText.orEmpty()) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("AI Writing Assistant", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(color = Violet100, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = Violet600)
                        Text(
                            text = "Offline Writing Examples Mode: Live generative Gemini AI requires enabling Firebase. You can explore safe, editable examples below — CVora never invents degrees or work history.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Navy900
                        )
                    }
                }
            }

            item {
                Text("Select Writing Task (14 Tools)", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AiActionType.entries) { action ->
                        FilterChip(
                            selected = selectedAction == action,
                            onClick = { selectedAction = action },
                            label = { Text(action.label) },
                            modifier = Modifier.testTag("ai_action_${action.name}")
                        )
                    }
                }
                Text(selectedAction.subtitle, style = MaterialTheme.typography.bodySmall, color = Slate500)
            }

            item {
                Text("Tone", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WritingTone.entries) { t ->
                        FilterChip(selected = selectedTone == t, onClick = { selectedTone = t }, label = { Text(t.label) })
                    }
                }
            }

            if (selectedAction == AiActionType.TRANSLATE_CONTENT) {
                item {
                    Text("Target Language", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SUPPORTED_LANGUAGES) { lang ->
                            FilterChip(selected = targetLanguage == lang.code, onClick = { targetLanguage = lang.code }, label = { Text(lang.nativeName) })
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = { Text("Source Text (Summary, Bullet, or Draft)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("ai_source_input")
                )
            }

            if (selectedAction == AiActionType.TAILOR_TO_JOB || selectedAction == AiActionType.GENERATE_COVER_LETTER) {
                item {
                    OutlinedTextField(
                        value = jobDescription,
                        onValueChange = { jobDescription = it },
                        label = { Text("Target Job Description / Company") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Button(
                    onClick = { viewModel.runAiAssist(selectedAction, inputText, jobDescription, targetLanguage, selectedTone) },
                    enabled = !aiLoading,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("ai_generate_btn")
                ) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Generate Editable Suggestion")
                }
            }

            aiResponse?.let { res ->
                item {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(res.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = editableOutput,
                                onValueChange = { editableOutput = it },
                                label = { Text("Review & Edit Before Inserting") },
                                minLines = 4,
                                modifier = Modifier.fillMaxWidth().testTag("ai_output_editor")
                            )

                            if (res.skillSuggestions.isNotEmpty()) {
                                Text("Tap any verified skill to add to CV:", style = MaterialTheme.typography.labelMedium)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    res.skillSuggestions.forEach { sk ->
                                        AssistChip(
                                            onClick = {
                                                viewModel.updateActiveCv { doc ->
                                                    if (doc.skills.any { it.name.equals(sk, true) }) doc
                                                    else doc.copy(skills = doc.skills + SkillItem(name = sk))
                                                }
                                                viewModel.showStatus("Added skill '$sk'")
                                            },
                                            label = { Text("+ $sk") }
                                        )
                                    }
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        viewModel.updateActiveCv { it.copy(summary = editableOutput) }
                                        viewModel.showStatus("Applied to Professional Summary")
                                    },
                                    modifier = Modifier.weight(1f).testTag("ai_apply_summary_btn")
                                ) {
                                    Text("Apply to Summary")
                                }
                                if (activeCv.workExperience.isNotEmpty()) {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.updateActiveCv { doc ->
                                                val firstId = doc.workExperience.first().id
                                                doc.copy(workExperience = doc.workExperience.map {
                                                    if (it.id == firstId) it.copy(responsibilities = editableOutput) else it
                                                })
                                            }
                                            viewModel.showStatus("Applied to latest Work Experience")
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Apply to Role #1")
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
