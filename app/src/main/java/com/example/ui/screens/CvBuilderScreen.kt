package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.AppLocalization
import com.example.localization.SUPPORTED_LANGUAGES
import com.example.model.*
import com.example.templates.ProfessionExamples
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber600
import com.example.ui.theme.Slate500
import com.example.viewmodel.CvoraViewModel

private enum class WizardStep(val title: String) {
    PERSONAL("Personal"),
    SUMMARY("Summary"),
    EXPERIENCE("Experience"),
    EDUCATION("Education"),
    SKILLS("Skills"),
    LANGUAGES("Languages"),
    SECTIONS("Sections")
}

@Composable
fun CvBuilderScreen(
    viewModel: CvoraViewModel,
    onOpenLiveEditor: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenAtsChecker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cv by viewModel.activeCv.collectAsState()
    val canUndo by viewModel.canUndo.collectAsState()
    val canRedo by viewModel.canRedo.collectAsState()

    var currentStep by remember { mutableStateOf(WizardStep.PERSONAL) }
    var showPhotoEditor by remember { mutableStateOf(false) }
    var showAddSectionDialog by remember { mutableStateOf(false) }
    var showProfessionPicker by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Top Builder Bar
        Surface(tonalElevation = 2.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedTextField(
                        value = cv.title,
                        onValueChange = { title -> viewModel.updateActiveCv { it.copy(title = title) } },
                        label = { Text("Document Title") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("cv_title_input")
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = { viewModel.undoCv() }, enabled = canUndo, modifier = Modifier.testTag("builder_undo_btn")) {
                        Icon(Icons.Default.Undo, contentDescription = "Undo")
                    }
                    IconButton(onClick = { viewModel.redoCv() }, enabled = canRedo, modifier = Modifier.testTag("builder_redo_btn")) {
                        Icon(Icons.Default.Redo, contentDescription = "Redo")
                    }
                    FilledTonalIconButton(onClick = onOpenLiveEditor, modifier = Modifier.testTag("open_live_editor_btn")) {
                        Icon(Icons.Default.Visibility, contentDescription = "Live Preview & Customize")
                    }
                }

                // Quick actions strip
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        AssistChip(
                            onClick = onOpenLiveEditor,
                            label = { Text("Live Preview & Design") },
                            leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = onOpenAiAssistant,
                            label = { Text("AI Writing Helper") },
                            leadingIcon = { Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = onOpenAtsChecker,
                            label = { Text("ATS Check") },
                            leadingIcon = { Icon(Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = onOpenExport,
                            label = { Text("Export") },
                            leadingIcon = { Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                }

                // Step Tabs
                ScrollableTabRow(
                    selectedTabIndex = WizardStep.entries.indexOf(currentStep),
                    edgePadding = 0.dp,
                    divider = {}
                ) {
                    WizardStep.entries.forEach { step ->
                        Tab(
                            selected = currentStep == step,
                            onClick = { currentStep = step },
                            text = { Text(step.title) },
                            modifier = Modifier.testTag("wizard_step_${step.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (cv.isSampleExample) {
            Surface(color = Amber100, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Sample Profession Data — Replace with your own personal details before exporting.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Amber600,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { viewModel.updateActiveCv { it.copy(isSampleExample = false) } }) {
                        Text("Dismiss")
                    }
                }
            }
        }

        // Step Form Body
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (currentStep) {
                WizardStep.PERSONAL -> {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Personal Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    FilledTonalButton(onClick = { showPhotoEditor = true }, modifier = Modifier.testTag("open_photo_editor_btn")) {
                                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (cv.personalInfo.photoPath.isNullOrBlank()) "Add Photo" else "Edit Photo")
                                    }
                                }

                                // Resume Language Selector (independent of UI language!)
                                Text("Resume Document Language", style = MaterialTheme.typography.labelMedium, color = Slate500)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(SUPPORTED_LANGUAGES) { lang ->
                                        FilterChip(
                                            selected = cv.resumeLanguage == lang.code,
                                            onClick = {
                                                viewModel.updateActiveCv {
                                                    it.copy(
                                                        resumeLanguage = lang.code,
                                                        customization = it.customization.copy(
                                                            fontFamilyId = if (lang.isRtl) "cairo" else it.customization.fontFamilyId
                                                        )
                                                    )
                                                }
                                            },
                                            label = { Text(lang.nativeName) }
                                        )
                                    }
                                }

                                val pi = cv.personalInfo
                                fun updatePi(block: (PersonalInfo) -> PersonalInfo) {
                                    viewModel.updateActiveCv { it.copy(personalInfo = block(it.personalInfo)) }
                                }

                                OutlinedTextField(value = pi.fullName, onValueChange = { v -> updatePi { it.copy(fullName = v) } }, label = { Text("Full Name *") }, modifier = Modifier.fillMaxWidth().testTag("pi_full_name"), singleLine = true)
                                OutlinedTextField(value = pi.professionalTitle, onValueChange = { v -> updatePi { it.copy(professionalTitle = v) } }, label = { Text("Professional Title") }, modifier = Modifier.fillMaxWidth().testTag("pi_title"), singleLine = true)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(value = pi.email, onValueChange = { v -> updatePi { it.copy(email = v) } }, label = { Text("Email") }, modifier = Modifier.weight(1f).testTag("pi_email"), singleLine = true)
                                    OutlinedTextField(value = pi.phone, onValueChange = { v -> updatePi { it.copy(phone = v) } }, label = { Text("Phone") }, modifier = Modifier.weight(1f).testTag("pi_phone"), singleLine = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(value = pi.city, onValueChange = { v -> updatePi { it.copy(city = v) } }, label = { Text("City") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = pi.country, onValueChange = { v -> updatePi { it.copy(country = v) } }, label = { Text("Country") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(value = pi.address, onValueChange = { v -> updatePi { it.copy(address = v) } }, label = { Text("Street Address") }, modifier = Modifier.weight(1.4f), singleLine = true)
                                    OutlinedTextField(value = pi.postalCode, onValueChange = { v -> updatePi { it.copy(postalCode = v) } }, label = { Text("Postal Code") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(value = pi.nationality, onValueChange = { v -> updatePi { it.copy(nationality = v) } }, label = { Text("Nationality (Optional)") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = pi.dateOfBirth, onValueChange = { v -> updatePi { it.copy(dateOfBirth = v) } }, label = { Text("Date of Birth (Optional)") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                OutlinedTextField(value = pi.linkedIn, onValueChange = { v -> updatePi { it.copy(linkedIn = v) } }, label = { Text("LinkedIn URL") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(value = pi.website, onValueChange = { v -> updatePi { it.copy(website = v) } }, label = { Text("Personal Website") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = pi.portfolio, onValueChange = { v -> updatePi { it.copy(portfolio = v) } }, label = { Text("Portfolio Link") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                OutlinedTextField(value = pi.socialLinks, onValueChange = { v -> updatePi { it.copy(socialLinks = v) } }, label = { Text("Other Social Links (GitHub, Behance, X)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            }
                        }
                    }
                }

                WizardStep.SUMMARY -> {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Professional Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    TextButton(onClick = { showProfessionPicker = true }) {
                                        Text("Browse Examples")
                                    }
                                }
                                OutlinedTextField(
                                    value = cv.summary,
                                    onValueChange = { v -> viewModel.updateActiveCv { it.copy(summary = v) } },
                                    label = { Text("Summary or Career Objective") },
                                    minLines = 5,
                                    modifier = Modifier.fillMaxWidth().testTag("summary_input")
                                )
                                Button(onClick = onOpenAiAssistant, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Get Writing Examples & Polish")
                                }
                            }
                        }
                    }
                }

                WizardStep.EXPERIENCE -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Work Experience (${cv.workExperience.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Button(
                                onClick = {
                                    viewModel.updateActiveCv { it.copy(workExperience = it.workExperience + WorkExperienceItem()) }
                                },
                                modifier = Modifier.testTag("add_experience_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Add Role")
                            }
                        }
                    }
                    itemsIndexed(cv.workExperience, key = { _, item -> item.id }) { idx, exp ->
                        fun updateExp(block: (WorkExperienceItem) -> WorkExperienceItem) {
                            viewModel.updateActiveCv { doc ->
                                doc.copy(workExperience = doc.workExperience.map { if (it.id == exp.id) block(it) else it })
                            }
                        }
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Role #${idx + 1}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = {
                                        viewModel.updateActiveCv { doc -> doc.copy(workExperience = doc.workExperience.filterNot { it.id == exp.id }) }
                                    }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete role")
                                    }
                                }
                                OutlinedTextField(value = exp.jobTitle, onValueChange = { v -> updateExp { it.copy(jobTitle = v) } }, label = { Text("Job Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = exp.companyName, onValueChange = { v -> updateExp { it.copy(companyName = v) } }, label = { Text("Company") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = exp.location, onValueChange = { v -> updateExp { it.copy(location = v) } }, label = { Text("Location") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(value = exp.startDate, onValueChange = { v -> updateExp { it.copy(startDate = v) } }, label = { Text("Start Date") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(
                                        value = if (exp.isCurrentlyWorking) "Present" else exp.endDate,
                                        onValueChange = { v -> updateExp { it.copy(endDate = v) } },
                                        enabled = !exp.isCurrentlyWorking,
                                        label = { Text("End Date") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = exp.isCurrentlyWorking, onCheckedChange = { c -> updateExp { it.copy(isCurrentlyWorking = c) } })
                                    Text("Currently working here", style = MaterialTheme.typography.bodyMedium)
                                }
                                OutlinedTextField(value = exp.responsibilities, onValueChange = { v -> updateExp { it.copy(responsibilities = v) } }, label = { Text("Responsibilities (one per line)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = exp.achievements, onValueChange = { v -> updateExp { it.copy(achievements = v) } }, label = { Text("Key Achievements & Metrics") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }

                WizardStep.EDUCATION -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Education (${cv.education.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Button(
                                onClick = { viewModel.updateActiveCv { it.copy(education = it.education + EducationItem()) } },
                                modifier = Modifier.testTag("add_education_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Add Degree")
                            }
                        }
                    }
                    itemsIndexed(cv.education, key = { _, item -> item.id }) { idx, edu ->
                        fun updateEdu(block: (EducationItem) -> EducationItem) {
                            viewModel.updateActiveCv { doc -> doc.copy(education = doc.education.map { if (it.id == edu.id) block(it) else it }) }
                        }
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Education #${idx + 1}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { viewModel.updateActiveCv { doc -> doc.copy(education = doc.education.filterNot { it.id == edu.id }) } }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete education")
                                    }
                                }
                                OutlinedTextField(value = edu.degree, onValueChange = { v -> updateEdu { it.copy(degree = v) } }, label = { Text("Degree / Diploma") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                OutlinedTextField(value = edu.institution, onValueChange = { v -> updateEdu { it.copy(institution = v) } }, label = { Text("Institution / University") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = edu.fieldOfStudy, onValueChange = { v -> updateEdu { it.copy(fieldOfStudy = v) } }, label = { Text("Field of Study") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = edu.location, onValueChange = { v -> updateEdu { it.copy(location = v) } }, label = { Text("Location") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = edu.startDate, onValueChange = { v -> updateEdu { it.copy(startDate = v) } }, label = { Text("Start Date") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = edu.graduationDate, onValueChange = { v -> updateEdu { it.copy(graduationDate = v) } }, label = { Text("Graduation Date") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                OutlinedTextField(value = edu.description, onValueChange = { v -> updateEdu { it.copy(description = v) } }, label = { Text("Description / Coursework") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = edu.achievements, onValueChange = { v -> updateEdu { it.copy(achievements = v) } }, label = { Text("Academic Achievements / GPA / Honors") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }

                WizardStep.SKILLS -> {
                    item {
                        var newSkillName by remember { mutableStateOf("") }
                        var newSkillCat by remember { mutableStateOf(SkillCategory.TECHNICAL) }
                        var newSkillLevel by remember { mutableIntStateOf(4) }
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Add Skill", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = newSkillName,
                                    onValueChange = { newSkillName = it },
                                    label = { Text("Skill name (e.g., Kotlin, Project Management)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("new_skill_input")
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(SkillCategory.entries) { cat ->
                                        FilterChip(selected = newSkillCat == cat, onClick = { newSkillCat = cat }, label = { Text(cat.label) })
                                    }
                                }
                                Text("Proficiency Level: $newSkillLevel / 5", style = MaterialTheme.typography.labelMedium)
                                Slider(value = newSkillLevel.toFloat(), onValueChange = { newSkillLevel = it.toInt() }, valueRange = 1f..5f, steps = 3)
                                Button(
                                    onClick = {
                                        if (newSkillName.isNotBlank()) {
                                            viewModel.updateActiveCv {
                                                it.copy(skills = it.skills + SkillItem(name = newSkillName.trim(), category = newSkillCat, proficiency = newSkillLevel))
                                            }
                                            newSkillName = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("add_skill_btn")
                                ) {
                                    Text("Add Skill")
                                }
                            }
                        }
                    }
                    items(cv.skills, key = { it.id }) { sk ->
                        ListItem(
                            headlineContent = { Text(sk.name, fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("${sk.category.label} • Level ${sk.proficiency}/5") },
                            trailingContent = {
                                Row {
                                    IconButton(onClick = {
                                        viewModel.updateActiveCv { doc ->
                                            doc.copy(skills = doc.skills.map { if (it.id == sk.id) it.copy(showProficiency = !it.showProficiency) else it })
                                        }
                                    }) {
                                        Icon(if (sk.showProficiency) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = "Toggle level display")
                                    }
                                    IconButton(onClick = {
                                        viewModel.updateActiveCv { doc -> doc.copy(skills = doc.skills.filterNot { it.id == sk.id }) }
                                    }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete skill")
                                    }
                                }
                            }
                        )
                        HorizontalDivider()
                    }
                }

                WizardStep.LANGUAGES -> {
                    item {
                        var langName by remember { mutableStateOf("") }
                        var prof by remember { mutableStateOf(LanguageProficiency.INTERMEDIATE) }
                        var cefr by remember { mutableStateOf(CefrLevel.B1) }
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Add Language", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = langName,
                                    onValueChange = { langName = it },
                                    label = { Text("Language (e.g., English, Arabic, French)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("new_language_input")
                                )
                                Text("Proficiency", style = MaterialTheme.typography.labelMedium)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(LanguageProficiency.entries) { p ->
                                        FilterChip(selected = prof == p, onClick = { prof = p }, label = { Text(p.label) })
                                    }
                                }
                                Text("CEFR Level", style = MaterialTheme.typography.labelMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    CefrLevel.entries.forEach { c ->
                                        FilterChip(selected = cefr == c, onClick = { cefr = c }, label = { Text(c.code) })
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (langName.isNotBlank()) {
                                            viewModel.updateActiveCv {
                                                it.copy(languages = it.languages + LanguageItem(language = langName.trim(), proficiency = prof, cefrLevel = cefr))
                                            }
                                            langName = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("add_language_btn")
                                ) {
                                    Text("Add Language")
                                }
                            }
                        }
                    }
                    items(cv.languages, key = { it.id }) { lg ->
                        ListItem(
                            headlineContent = { Text(lg.language, fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("${lg.proficiency.label} • CEFR ${lg.cefrLevel.code}") },
                            trailingContent = {
                                IconButton(onClick = {
                                    viewModel.updateActiveCv { doc -> doc.copy(languages = doc.languages.filterNot { it.id == lg.id }) }
                                }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remove language")
                                }
                            }
                        )
                        HorizontalDivider()
                    }
                }

                WizardStep.SECTIONS -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Sections & Ordering", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Reorder, rename, hide, duplicate, or add custom sections. Empty sections never export.", style = MaterialTheme.typography.bodySmall, color = Slate500)
                            }
                            Button(onClick = { showAddSectionDialog = true }, modifier = Modifier.testTag("add_custom_section_btn")) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Add Section")
                            }
                        }
                    }

                    // Ordered Section Config Cards
                    val sortedConfigs = cv.sectionConfigs.sortedBy { it.orderIndex }
                    itemsIndexed(sortedConfigs, key = { _, cfg -> cfg.key }) { idx, cfg ->
                        val extra = cv.additionalSections.firstOrNull { it.id == cfg.key }
                        val defaultName = extra?.customTitle?.takeIf { it.isNotBlank() }
                            ?: extra?.type?.defaultTitle
                            ?: AppLocalization.sectionTitle(cfg.key, cv.resumeLanguage)
                        var renameMode by remember(cfg.key) { mutableStateOf(false) }
                        var renameDraft by remember(cfg.key, cfg.customTitle) { mutableStateOf(cfg.customTitle ?: defaultName) }

                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (renameMode) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                OutlinedTextField(
                                                    value = renameDraft,
                                                    onValueChange = { renameDraft = it },
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                IconButton(onClick = {
                                                    viewModel.renameSection(cfg.key, renameDraft)
                                                    renameMode = false
                                                }) {
                                                    Icon(Icons.Default.Check, contentDescription = "Save heading")
                                                }
                                            }
                                        } else {
                                            Text(cfg.customTitle ?: defaultName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(if (cfg.isVisible) "Visible" else "Hidden", style = MaterialTheme.typography.labelSmall, color = Slate500)
                                        }
                                    }
                                    IconButton(onClick = { viewModel.moveSection(cfg.key, -1) }, enabled = idx > 0) {
                                        Icon(Icons.Default.ArrowUpward, contentDescription = "Move up")
                                    }
                                    IconButton(onClick = { viewModel.moveSection(cfg.key, 1) }, enabled = idx < sortedConfigs.lastIndex) {
                                        Icon(Icons.Default.ArrowDownward, contentDescription = "Move down")
                                    }
                                    IconButton(onClick = { viewModel.toggleSectionVisibility(cfg.key) }) {
                                        Icon(if (cfg.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = "Toggle visibility")
                                    }
                                    IconButton(onClick = { renameMode = !renameMode }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Rename section")
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = cfg.pageBreakBefore,
                                        onClick = { viewModel.toggleSectionPageBreak(cfg.key) },
                                        label = { Text("Page Break Before") }
                                    )
                                    if (extra != null) {
                                        OutlinedButton(onClick = { viewModel.duplicateAdditionalSection(extra.id) }) {
                                            Text("Duplicate")
                                        }
                                        IconButton(onClick = { viewModel.removeAdditionalSection(extra.id) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Remove section")
                                        }
                                    }
                                }

                                // If this is an additional section, allow editing its entries right here!
                                if (extra != null) {
                                    extra.entries.forEach { entry ->
                                        fun updateEntry(block: (GenericEntry) -> GenericEntry) {
                                            viewModel.updateActiveCv { doc ->
                                                doc.copy(additionalSections = doc.additionalSections.map { sec ->
                                                    if (sec.id == extra.id) sec.copy(entries = sec.entries.map { if (it.id == entry.id) block(it) else it })
                                                    else sec
                                                })
                                            }
                                        }
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            OutlinedTextField(value = entry.title, onValueChange = { v -> updateEntry { it.copy(title = v) } }, label = { Text("Item Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                OutlinedTextField(value = entry.subtitle, onValueChange = { v -> updateEntry { it.copy(subtitle = v) } }, label = { Text("Organization / Subtitle") }, modifier = Modifier.weight(1f), singleLine = true)
                                                OutlinedTextField(value = entry.dateRange, onValueChange = { v -> updateEntry { it.copy(dateRange = v) } }, label = { Text("Date") }, modifier = Modifier.weight(0.7f), singleLine = true)
                                            }
                                            OutlinedTextField(value = entry.description, onValueChange = { v -> updateEntry { it.copy(description = v) } }, label = { Text("Details") }, modifier = Modifier.fillMaxWidth())
                                        }
                                    }
                                    TextButton(onClick = {
                                        viewModel.updateActiveCv { doc ->
                                            doc.copy(additionalSections = doc.additionalSections.map { sec ->
                                                if (sec.id == extra.id) sec.copy(entries = sec.entries + GenericEntry()) else sec
                                            })
                                        }
                                    }) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Add Entry to ${cfg.customTitle ?: defaultName}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Wizard Navigation Bar
        Surface(tonalElevation = 3.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val idx = WizardStep.entries.indexOf(currentStep)
                OutlinedButton(
                    onClick = { if (idx > 0) currentStep = WizardStep.entries[idx - 1] },
                    enabled = idx > 0
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Previous")
                }

                if (idx < WizardStep.entries.lastIndex) {
                    Button(
                        onClick = { currentStep = WizardStep.entries[idx + 1] },
                        modifier = Modifier.testTag("wizard_next_btn")
                    ) {
                        Text("Next: ${WizardStep.entries[idx + 1].title}")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                } else {
                    Button(onClick = onOpenLiveEditor, modifier = Modifier.testTag("wizard_finish_preview_btn")) {
                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Live Preview & Export")
                    }
                }
            }
        }
    }

    if (showPhotoEditor) {
        ProfilePhotoEditorDialog(
            initialPhotoPath = cv.personalInfo.photoPath,
            initialAdjustments = cv.customization.photoAdjustments,
            initialShape = cv.customization.photoShape,
            onDismiss = { showPhotoEditor = false },
            onSavePhoto = { path, adj, shape ->
                viewModel.updateActiveCv { doc ->
                    doc.copy(
                        personalInfo = doc.personalInfo.copy(photoPath = path),
                        customization = doc.customization.copy(
                            photoAdjustments = adj,
                            photoShape = shape,
                            showPhoto = path != null
                        )
                    )
                }
            }
        )
    }

    if (showAddSectionDialog) {
        var customName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddSectionDialog = false },
            title = { Text("Add Resume Section") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        OutlinedTextField(
                            value = customName,
                            onValueChange = { customName = it },
                            label = { Text("Custom title (if selecting Custom Section)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    items(AdditionalSectionType.entries) { type ->
                        ListItem(
                            headlineContent = { Text(type.defaultTitle) },
                            modifier = Modifier.fillMaxWidth(),
                            trailingContent = {
                                TextButton(onClick = {
                                    viewModel.addAdditionalSection(type, customName)
                                    showAddSectionDialog = false
                                }) { Text("Add") }
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddSectionDialog = false }) { Text("Close") }
            }
        )
    }

    if (showProfessionPicker) {
        AlertDialog(
            onDismissRequest = { showProfessionPicker = false },
            title = { Text("Insert Profession Summary Example") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ProfessionExamples.all, key = { it.id }) { ex ->
                        ElevatedCard(onClick = {
                            viewModel.updateActiveCv { it.copy(summary = ex.sampleSummaryOptions.first()) }
                            showProfessionPicker = false
                        }) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(ex.professionTitle, fontWeight = FontWeight.Bold)
                                Text(ex.sampleSummaryOptions.first(), style = MaterialTheme.typography.bodySmall, maxLines = 3)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showProfessionPicker = false }) { Text("Close") } }
        )
    }
}
