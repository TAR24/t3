package com.example.model

import com.squareup.moshi.JsonClass
import java.util.UUID

@JsonClass(generateAdapter = true)
data class DocumentFolder(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val colorHex: String = "#7C5CFF",
    val createdAt: Long = System.currentTimeMillis()
)

enum class JobApplicationStatus(val label: String) {
    SAVED("Saved"),
    APPLIED("Applied"),
    INTERVIEW("Interview"),
    OFFER("Offer"),
    ARCHIVED("Archived")
}

@JsonClass(generateAdapter = true)
data class JobApplicationItem(
    val id: String = UUID.randomUUID().toString(),
    val company: String,
    val roleTitle: String,
    val location: String = "",
    val status: JobApplicationStatus = JobApplicationStatus.APPLIED,
    val appliedDate: String = "",
    val linkedCvId: String? = null,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

enum class ThemeMode(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Light Mode"),
    DARK("Dark Mode")
}

data class AppSettings(
    val appLanguage: String = "en",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultResumeLanguage: String = "en",
    val defaultPaperSize: PaperSize = PaperSize.A4,
    val defaultExportFormat: ExportFormat = ExportFormat.PDF,
    val notificationsEnabled: Boolean = true,
    val biometricLockEnabled: Boolean = false,
    val cloudSyncConsentGiven: Boolean = false,
    val isPremiumUnlocked: Boolean = false
)

@JsonClass(generateAdapter = true)
data class CvoraBackupBundle(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val resumes: List<CvDocument> = emptyList(),
    val coverLetters: List<CoverLetterDocument> = emptyList(),
    val folders: List<DocumentFolder> = emptyList(),
    val jobApplications: List<JobApplicationItem> = emptyList()
)
