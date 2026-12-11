package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiActionType
import com.example.ai.AiAssistantRepository
import com.example.ai.AiAssistantResponse
import com.example.ai.OfflineWritingExamplesAiRepository
import com.example.ai.WritingTone
import com.example.data.CvoraRepository
import com.example.engine.*
import com.example.model.*
import com.example.templates.ProfessionExample
import com.example.templates.TemplateCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class CvoraViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CvoraRepository(application)
    private val aiRepository: AiAssistantRepository = OfflineWritingExamplesAiRepository()

    val settings: StateFlow<AppSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val allResumes: StateFlow<List<CvDocument>> = repository.resumesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeResumes: StateFlow<List<CvDocument>> = allResumes
        .map { list -> list.filter { !it.isDeleted } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trashedResumes: StateFlow<List<CvDocument>> = allResumes
        .map { list -> list.filter { it.isDeleted } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCoverLetters: StateFlow<List<CoverLetterDocument>> = repository.coverLettersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeCoverLetters: StateFlow<List<CoverLetterDocument>> = allCoverLetters
        .map { list -> list.filter { !it.isDeleted } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trashedCoverLetters: StateFlow<List<CoverLetterDocument>> = allCoverLetters
        .map { list -> list.filter { it.isDeleted } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val folders: StateFlow<List<DocumentFolder>> = repository.foldersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val jobApplications: StateFlow<List<JobApplicationItem>> = repository.jobApplicationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeCv = MutableStateFlow(CvDocument())
    val activeCv: StateFlow<CvDocument> = _activeCv.asStateFlow()

    private val undoStack = ArrayDeque<CvDocument>()
    private val redoStack = ArrayDeque<CvDocument>()
    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()
    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private val _activeCoverLetter = MutableStateFlow(CoverLetterDocument())
    val activeCoverLetter: StateFlow<CoverLetterDocument> = _activeCoverLetter.asStateFlow()

    private val _atsResult = MutableStateFlow<AtsAnalysisResult?>(null)
    val atsResult: StateFlow<AtsAnalysisResult?> = _atsResult.asStateFlow()

    private val _aiResponse = MutableStateFlow<AiAssistantResponse?>(null)
    val aiResponse: StateFlow<AiAssistantResponse?> = _aiResponse.asStateFlow()
    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _importState = MutableStateFlow<ImportedCvResult?>(null)
    val importState: StateFlow<ImportedCvResult?> = _importState.asStateFlow()
    private val _importLoading = MutableStateFlow(false)
    val importLoading: StateFlow<Boolean> = _importLoading.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private var autoSaveJob: Job? = null
    private var clSaveJob: Job? = null

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showStatus(msg: String) {
        _statusMessage.value = msg
    }

    fun markUnlocked() {
        _isUnlocked.value = true
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { repository.updateSettings(transform) }
    }

    fun createNewCv(templateId: String = "mod_aurora_indigo"): CvDocument {
        val s = settings.value
        val tmpl = TemplateCatalog.findById(templateId)
        val newCv = CvDocument(
            id = UUID.randomUUID().toString(),
            title = "My Resume ${(activeResumes.value.size + 1)}",
            resumeLanguage = s.defaultResumeLanguage,
            templateId = tmpl.id,
            customization = tmpl.customization.copy(
                paperSize = s.defaultPaperSize,
                fontFamilyId = if (s.defaultResumeLanguage == "ar") "cairo" else tmpl.customization.fontFamilyId
            )
        )
        loadCvIntoEditor(newCv, saveImmediately = true)
        return newCv
    }

    fun createCvFromProfessionExample(example: ProfessionExample): CvDocument {
        val sample = example.buildSampleCv().copy(
            id = UUID.randomUUID().toString(),
            title = "${example.professionTitle} Resume",
            isSampleExample = true
        )
        loadCvIntoEditor(sample, saveImmediately = true)
        return sample
    }

    fun openCv(cv: CvDocument) {
        loadCvIntoEditor(cv, saveImmediately = false)
    }

    private fun loadCvIntoEditor(cv: CvDocument, saveImmediately: Boolean) {
        undoStack.clear()
        redoStack.clear()
        _canUndo.value = false
        _canRedo.value = false
        _activeCv.value = cv
        _atsResult.value = AtsAnalyzerEngine.analyze(cv)
        if (saveImmediately) {
            viewModelScope.launch { repository.saveResume(cv) }
        }
    }

    fun updateActiveCv(recordHistory: Boolean = true, transform: (CvDocument) -> CvDocument) {
        val prev = _activeCv.value
        val next = transform(prev).copy(updatedAt = System.currentTimeMillis())
        if (next == prev) return
        if (recordHistory) {
            if (undoStack.size >= 40) undoStack.removeFirst()
            undoStack.addLast(prev)
            redoStack.clear()
            _canUndo.value = undoStack.isNotEmpty()
            _canRedo.value = false
        }
        _activeCv.value = next
        _atsResult.value = AtsAnalyzerEngine.analyze(next)
        scheduleAutoSave(next)
    }

    fun undoCv() {
        if (undoStack.isEmpty()) return
        val current = _activeCv.value
        val previous = undoStack.removeLast()
        redoStack.addLast(current)
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
        _activeCv.value = previous
        _atsResult.value = AtsAnalyzerEngine.analyze(previous)
        scheduleAutoSave(previous)
    }

    fun redoCv() {
        if (redoStack.isEmpty()) return
        val current = _activeCv.value
        val next = redoStack.removeLast()
        undoStack.addLast(current)
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
        _activeCv.value = next
        _atsResult.value = AtsAnalyzerEngine.analyze(next)
        scheduleAutoSave(next)
    }

    private fun scheduleAutoSave(cv: CvDocument) {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(350)
            repository.saveResume(cv)
        }
    }

    fun saveActiveCvNow() {
        viewModelScope.launch {
            repository.saveResume(_activeCv.value)
            _statusMessage.value = "Saved locally"
        }
    }

    fun switchTemplate(templateId: String) {
        val tmpl = TemplateCatalog.findById(templateId)
        updateActiveCv { cv ->
            cv.copy(
                templateId = tmpl.id,
                customization = tmpl.customization.copy(
                    paperSize = cv.customization.paperSize,
                    photoAdjustments = cv.customization.photoAdjustments,
                    fontFamilyId = if (cv.resumeLanguage == "ar") "cairo" else tmpl.customization.fontFamilyId
                )
            )
        }
    }

    fun resetCustomizationToDefault() {
        val tmpl = TemplateCatalog.findById(_activeCv.value.templateId)
        updateActiveCv { cv ->
            cv.copy(customization = tmpl.customization.copy(photoAdjustments = cv.customization.photoAdjustments))
        }
        showStatus("Template customization reset to default")
    }

    // Section Ordering, Visibility, Renaming, Duplication
    fun moveSection(key: String, delta: Int) {
        updateActiveCv { cv ->
            val sorted = cv.sectionConfigs.sortedBy { it.orderIndex }.toMutableList()
            val idx = sorted.indexOfFirst { it.key == key }
            if (idx == -1) return@updateActiveCv cv
            val target = (idx + delta).coerceIn(0, sorted.lastIndex)
            if (target == idx) return@updateActiveCv cv
            val item = sorted.removeAt(idx)
            sorted.add(target, item)
            cv.copy(sectionConfigs = sorted.mapIndexed { i, s -> s.copy(orderIndex = i) })
        }
    }

    fun toggleSectionVisibility(key: String) {
        updateActiveCv { cv ->
            cv.copy(sectionConfigs = cv.sectionConfigs.map {
                if (it.key == key) it.copy(isVisible = !it.isVisible) else it
            })
        }
    }

    fun toggleSectionPageBreak(key: String) {
        updateActiveCv { cv ->
            cv.copy(sectionConfigs = cv.sectionConfigs.map {
                if (it.key == key) it.copy(pageBreakBefore = !it.pageBreakBefore) else it
            })
        }
    }

    fun renameSection(key: String, newTitle: String) {
        updateActiveCv { cv ->
            cv.copy(sectionConfigs = cv.sectionConfigs.map {
                if (it.key == key) it.copy(customTitle = newTitle.ifBlank { null }) else it
            })
        }
    }

    fun addAdditionalSection(type: AdditionalSectionType, customTitle: String = "") {
        val id = UUID.randomUUID().toString()
        val newSec = AdditionalSectionItem(
            id = id,
            type = type,
            customTitle = if (type == AdditionalSectionType.CUSTOM) customTitle.ifBlank { "Custom Section" } else "",
            entries = listOf(GenericEntry(title = ""))
        )
        updateActiveCv { cv ->
            val nextOrder = (cv.sectionConfigs.maxOfOrNull { it.orderIndex } ?: 4) + 1
            cv.copy(
                additionalSections = cv.additionalSections + newSec,
                sectionConfigs = cv.sectionConfigs + SectionConfig(key = id, orderIndex = nextOrder)
            )
        }
    }

    fun duplicateAdditionalSection(sectionId: String) {
        updateActiveCv { cv ->
            val src = cv.additionalSections.firstOrNull { it.id == sectionId } ?: return@updateActiveCv cv
            val newId = UUID.randomUUID().toString()
            val copy = src.copy(
                id = newId,
                customTitle = (src.customTitle.ifBlank { src.type.defaultTitle }) + " (Copy)"
            )
            val nextOrder = (cv.sectionConfigs.maxOfOrNull { it.orderIndex } ?: 4) + 1
            cv.copy(
                additionalSections = cv.additionalSections + copy,
                sectionConfigs = cv.sectionConfigs + SectionConfig(key = newId, customTitle = copy.customTitle, orderIndex = nextOrder)
            )
        }
    }

    fun removeAdditionalSection(sectionId: String) {
        updateActiveCv { cv ->
            cv.copy(
                additionalSections = cv.additionalSections.filterNot { it.id == sectionId },
                sectionConfigs = cv.sectionConfigs.filterNot { it.key == sectionId }
            )
        }
    }

    // Document Management
    fun duplicateResume(cv: CvDocument) {
        viewModelScope.launch {
            val copy = cv.copy(
                id = UUID.randomUUID().toString(),
                title = "${cv.title} (Copy)",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            repository.saveResume(copy)
            showStatus("Duplicated '${cv.title}'")
        }
    }

    fun renameResume(cv: CvDocument, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            val updated = cv.copy(title = newName.trim())
            repository.saveResume(updated)
            if (_activeCv.value.id == cv.id) _activeCv.value = updated
        }
    }

    fun toggleFavoriteResume(cv: CvDocument) {
        viewModelScope.launch {
            val updated = cv.copy(isFavorite = !cv.isFavorite)
            repository.saveResume(updated)
            if (_activeCv.value.id == cv.id) _activeCv.value = updated
        }
    }

    fun assignResumeFolder(cv: CvDocument, folderId: String?) {
        viewModelScope.launch {
            val updated = cv.copy(folderId = folderId)
            repository.saveResume(updated)
            if (_activeCv.value.id == cv.id) _activeCv.value = updated
        }
    }

    fun moveResumeToTrash(cv: CvDocument) {
        viewModelScope.launch {
            repository.moveResumeToTrash(cv)
            showStatus("Moved to Trash")
        }
    }

    fun restoreResume(cv: CvDocument) {
        viewModelScope.launch {
            repository.restoreResume(cv)
            showStatus("Restored '${cv.title}'")
        }
    }

    fun deleteResumeForever(id: String) {
        viewModelScope.launch {
            repository.deleteResumeForever(id)
            showStatus("Deleted permanently")
        }
    }

    // Cover Letters
    fun createNewCoverLetter(fromCv: CvDocument? = null): CoverLetterDocument {
        val s = settings.value
        val today = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date())
        val cl = CoverLetterDocument(
            id = UUID.randomUUID().toString(),
            title = if (fromCv != null) "Cover Letter – ${fromCv.personalInfo.fullName.ifBlank { fromCv.title }}" else "Cover Letter ${(activeCoverLetters.value.size + 1)}",
            linkedCvId = fromCv?.id,
            language = fromCv?.resumeLanguage ?: s.defaultResumeLanguage,
            applicantName = fromCv?.personalInfo?.fullName.orEmpty(),
            applicantTitle = fromCv?.personalInfo?.professionalTitle.orEmpty(),
            applicantEmail = fromCv?.personalInfo?.email.orEmpty(),
            applicantPhone = fromCv?.personalInfo?.phone.orEmpty(),
            applicantAddress = listOfNotNull(fromCv?.personalInfo?.city?.takeIf { it.isNotBlank() }, fromCv?.personalInfo?.country?.takeIf { it.isNotBlank() }).joinToString(", "),
            dateText = today,
            openingParagraph = "I am writing to express my strong interest in the open role at your organization. With my background in ${fromCv?.personalInfo?.professionalTitle?.ifBlank { "this field" } ?: "this field"}, I am confident I can bring immediate value to your team.",
            experienceParagraph = fromCv?.summary?.takeIf { it.isNotBlank() } ?: "Throughout my career, I have consistently delivered high-quality work, collaborated effectively across teams, and solved complex operational challenges.",
            motivationParagraph = "I admire your team's commitment to excellence and innovation, and I look forward to contributing my hands-on expertise to your upcoming goals.",
            skillsParagraph = if (fromCv != null && fromCv.skills.isNotEmpty()) "Core strengths I bring include ${fromCv.skills.take(5).joinToString(", ") { it.name }}." else "My core strengths include structured problem-solving, clear communication, and reliable execution.",
            closingParagraph = "Thank you for considering my application. I welcome the opportunity to discuss how my background aligns with your team's needs.",
            signatureName = fromCv?.personalInfo?.fullName.orEmpty(),
            primaryColorHex = fromCv?.customization?.primaryColorHex ?: "#0F1E3D",
            secondaryColorHex = fromCv?.customization?.secondaryColorHex ?: "#7C5CFF",
            fontFamilyId = fromCv?.customization?.fontFamilyId ?: "inter",
            paperSize = fromCv?.customization?.paperSize ?: s.defaultPaperSize
        )
        _activeCoverLetter.value = cl
        viewModelScope.launch { repository.saveCoverLetter(cl) }
        return cl
    }

    fun openCoverLetter(cl: CoverLetterDocument) {
        _activeCoverLetter.value = cl
    }

    fun updateActiveCoverLetter(transform: (CoverLetterDocument) -> CoverLetterDocument) {
        val next = transform(_activeCoverLetter.value).copy(updatedAt = System.currentTimeMillis())
        _activeCoverLetter.value = next
        clSaveJob?.cancel()
        clSaveJob = viewModelScope.launch {
            delay(350)
            repository.saveCoverLetter(next)
        }
    }

    fun applyCvInfoToActiveCoverLetter(cv: CvDocument) {
        updateActiveCoverLetter { cl ->
            cl.copy(
                linkedCvId = cv.id,
                applicantName = cv.personalInfo.fullName,
                applicantTitle = cv.personalInfo.professionalTitle,
                applicantEmail = cv.personalInfo.email,
                applicantPhone = cv.personalInfo.phone,
                applicantAddress = listOf(cv.personalInfo.city, cv.personalInfo.country).filter { it.isNotBlank() }.joinToString(", "),
                signatureName = cv.personalInfo.fullName,
                primaryColorHex = cv.customization.primaryColorHex,
                secondaryColorHex = cv.customization.secondaryColorHex,
                fontFamilyId = cv.customization.fontFamilyId,
                paperSize = cv.customization.paperSize
            )
        }
        showStatus("Synced contact & design from '${cv.title}'")
    }

    fun moveCoverLetterToTrash(cl: CoverLetterDocument) {
        viewModelScope.launch { repository.moveCoverLetterToTrash(cl) }
    }

    fun restoreCoverLetter(cl: CoverLetterDocument) {
        viewModelScope.launch { repository.restoreCoverLetter(cl) }
    }

    fun deleteCoverLetterForever(id: String) {
        viewModelScope.launch { repository.deleteCoverLetterForever(id) }
    }

    // Folders & Jobs
    fun createFolder(name: String, colorHex: String = "#7C5CFF") {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.saveFolder(DocumentFolder(name = name.trim(), colorHex = colorHex))
        }
    }

    fun deleteFolder(id: String) {
        viewModelScope.launch { repository.deleteFolder(id) }
    }

    fun saveJobApplication(job: JobApplicationItem) {
        viewModelScope.launch { repository.saveJobApplication(job) }
    }

    fun deleteJobApplication(id: String) {
        viewModelScope.launch { repository.deleteJobApplication(id) }
    }

    // ATS Analysis
    fun runAtsAnalysis(cv: CvDocument, jobDescription: String) {
        _atsResult.value = AtsAnalyzerEngine.analyze(cv, jobDescription)
    }

    // AI Writing Assistant
    fun runAiAssist(
        action: AiActionType,
        inputText: String,
        targetJobDescription: String = "",
        targetLanguage: String = "en",
        tone: WritingTone = WritingTone.EXECUTIVE
    ) {
        viewModelScope.launch {
            _aiLoading.value = true
            val res = withContext(Dispatchers.Default) {
                aiRepository.runAssist(
                    action = action,
                    cv = _activeCv.value,
                    inputText = inputText,
                    targetJobDescription = targetJobDescription,
                    targetLanguage = targetLanguage,
                    tone = tone
                )
            }
            _aiResponse.value = res
            _aiLoading.value = false
        }
    }

    // Import Existing CV
    fun importCvFromUri(uri: Uri, mimeType: String?) {
        viewModelScope.launch {
            _importLoading.value = true
            val result = CvImportEngine.importFromUri(getApplication(), uri, mimeType)
            _importLoading.value = false
            result.onSuccess {
                _importState.value = it
            }.onFailure {
                showStatus(it.message ?: "Unable to extract CV")
            }
        }
    }

    fun clearImportState() {
        _importState.value = null
    }

    fun confirmImportedCv(cv: CvDocument) {
        loadCvIntoEditor(cv, saveImmediately = true)
        _importState.value = null
        showStatus("Imported CV saved to My Documents")
    }

    // Exports & Sharing
    suspend fun exportCvFile(
        cv: CvDocument,
        format: ExportFormat,
        customFileName: String,
        imageQuality: Int = 92,
        dpiScale: Float = 2.5f,
        selectedPages: Set<Int>? = null
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val ctx = getApplication<Application>()
            when (format) {
                ExportFormat.PDF -> CvExportEngine.generateCvPdfFile(ctx, cv, customFileName, selectedPages)
                ExportFormat.DOCX -> CvExportEngine.generateCvDocxFile(ctx, cv, customFileName)
                ExportFormat.JPG, ExportFormat.PNG -> {
                    val files = CvExportEngine.generateCvImageFiles(ctx, cv, customFileName, format, imageQuality, dpiScale, selectedPages)
                    files.firstOrNull() ?: error("No pages generated")
                }
                ExportFormat.TXT -> CvExportEngine.generateCvTxtFile(ctx, cv, customFileName)
                ExportFormat.HTML -> CvExportEngine.generateCvHtmlFile(ctx, cv, customFileName)
            }
        }
    }

    fun shareExportedFile(file: File, mimeType: String) {
        val ctx = getApplication<Application>()
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(Intent.createChooser(intent, "Share ${file.name}").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    suspend fun exportBackupJsonString(): String = repository.exportBackupJson()

    fun restoreBackupFromJson(json: String) {
        viewModelScope.launch {
            repository.importBackupJson(json).onSuccess { count ->
                showStatus("Restored $count items from backup")
            }.onFailure {
                showStatus("Backup restore failed: ${it.message}")
            }
        }
    }

    fun deleteAllPersonalData() {
        viewModelScope.launch {
            repository.deleteAllPersonalData()
            _activeCv.value = CvDocument()
            _activeCoverLetter.value = CoverLetterDocument()
            showStatus("All local resumes, cover letters, and data cleared")
        }
    }
}
