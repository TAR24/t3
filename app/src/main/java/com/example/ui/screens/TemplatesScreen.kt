package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.LocalAppStrings
import com.example.model.*
import com.example.templates.CvTemplate
import com.example.templates.TemplateCatalog
import com.example.templates.TemplateCategory
import com.example.ui.components.CvDocumentPreviewCard
import com.example.ui.theme.Slate500
import com.example.ui.theme.Violet600

@Composable
fun TemplatesScreen(
    activeCv: CvDocument,
    onSelectTemplate: (CvTemplate) -> Unit,
    onCreateWithTemplate: (CvTemplate) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(TemplateCategory.ALL) }
    var previewWithMyInfo by remember { mutableStateOf(false) }
    var inspectedTemplate by remember { mutableStateOf<CvTemplate?>(null) }

    val basePreviewCv = remember(activeCv, previewWithMyInfo) {
        if (previewWithMyInfo && activeCv.personalInfo.fullName.isNotBlank()) {
            activeCv
        } else {
            CvDocument(
                title = "Elena Rostova",
                personalInfo = PersonalInfo(
                    fullName = "Elena Rostova",
                    professionalTitle = "Product Operations Lead",
                    email = "elena.rostova@mail.com",
                    phone = "+1 415 555 0192",
                    city = "San Francisco",
                    country = "USA",
                    linkedIn = "linkedin.com/in/elenarostova"
                ),
                summary = "Strategic Operations Leader with 7+ years optimizing cross-functional workflows and product launches.",
                workExperience = listOf(
                    WorkExperienceItem(
                        jobTitle = "Product Operations Lead",
                        companyName = "Apex Digital",
                        startDate = "2022",
                        isCurrentlyWorking = true,
                        responsibilities = "Scaled release governance across 6 engineering squads."
                    )
                ),
                education = listOf(
                    EducationItem(degree = "M.B.A.", institution = "UC Berkeley", startDate = "2018", graduationDate = "2020")
                ),
                skills = listOf(
                    SkillItem(name = "Program Management", proficiency = 5),
                    SkillItem(name = "Data Analytics", proficiency = 4),
                    SkillItem(name = "Stakeholder Alignment", proficiency = 5)
                ),
                languages = listOf(
                    LanguageItem(language = "English", proficiency = LanguageProficiency.NATIVE, cefrLevel = CefrLevel.C2),
                    LanguageItem(language = "French", proficiency = LanguageProficiency.FLUENT, cefrLevel = CefrLevel.C1)
                )
            )
        }
    }

    val filtered = remember(searchQuery, selectedCategory) {
        TemplateCatalog.templates.filter { tmpl ->
            val catMatch = selectedCategory == TemplateCategory.ALL || selectedCategory in tmpl.categories
            val q = searchQuery.trim().lowercase()
            val textMatch = q.isBlank() || tmpl.name.lowercase().contains(q) || tmpl.subtitle.lowercase().contains(q)
            catMatch && textMatch
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(strings.proTemplates, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${filtered.size} of ${TemplateCatalog.templates.size} curated designs", style = MaterialTheme.typography.bodySmall, color = Slate500)
                }
                FilterChip(
                    selected = previewWithMyInfo,
                    onClick = { previewWithMyInfo = !previewWithMyInfo },
                    label = { Text("My Info") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchTemplates) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("template_search_input")
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(TemplateCategory.entries) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category.displayName) },
                    modifier = Modifier.testTag("template_cat_${category.name}")
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val cols = if (maxWidth > 720.dp) 3 else 2
            LazyVerticalGrid(
                columns = GridCells.Fixed(cols),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { template ->
                    val isCurrent = activeCv.templateId == template.id
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { inspectedTemplate = template }
                            .testTag("template_card_${template.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box {
                                CvDocumentPreviewCard(
                                    cv = basePreviewCv.copy(
                                        templateId = template.id,
                                        customization = template.customization
                                    ),
                                    isMiniature = true,
                                    elevation = 2.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (isCurrent) {
                                    Surface(
                                        color = Violet600,
                                        shape = RoundedCornerShape(99.dp),
                                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                                    ) {
                                        Text("Active", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                } else if (template.isPremium) {
                                    Surface(
                                        color = Color(0xFF0F1E3D).copy(alpha = 0.85f),
                                        shape = RoundedCornerShape(99.dp),
                                        modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                                    ) {
                                        Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(11.dp))
                                            Text("Pro", color = Color.White, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                            Text(template.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(template.subtitle, style = MaterialTheme.typography.bodySmall, color = Slate500, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }

    inspectedTemplate?.let { tmpl ->
        AlertDialog(
            onDismissRequest = { inspectedTemplate = null },
            title = { Text(tmpl.name, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CvDocumentPreviewCard(
                        cv = basePreviewCv.copy(templateId = tmpl.id, customization = tmpl.customization),
                        isMiniature = false,
                        elevation = 4.dp,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)
                    )
                    Text(tmpl.subtitle, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Categories: ${tmpl.categories.joinToString(", ") { it.displayName }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSelectTemplate(tmpl)
                        inspectedTemplate = null
                    },
                    modifier = Modifier.testTag("apply_template_button")
                ) {
                    Text("Apply to Current CV")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onCreateWithTemplate(tmpl)
                        inspectedTemplate = null
                    },
                    modifier = Modifier.testTag("new_cv_with_template_button")
                ) {
                    Text("Start New CV")
                }
            }
        )
    }
}
