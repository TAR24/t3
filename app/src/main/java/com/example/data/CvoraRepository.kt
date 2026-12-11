package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.example.data.local.CoverLetterEntity
import com.example.data.local.CvoraDao
import com.example.data.local.CvoraDatabase
import com.example.data.local.FolderEntity
import com.example.data.local.JobApplicationEntity
import com.example.data.local.ResumeEntity
import com.example.model.AppSettings
import com.example.model.CoverLetterDocument
import com.example.model.CvDocument
import com.example.model.CvoraBackupBundle
import com.example.model.DocumentFolder
import com.example.model.ExportFormat
import com.example.model.JobApplicationItem
import com.example.model.PaperSize
import com.example.model.ThemeMode
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "cvora_settings")

class CvoraRepository(private val context: Context) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val cvAdapter = moshi.adapter(CvDocument::class.java)
    private val clAdapter = moshi.adapter(CoverLetterDocument::class.java)
    private val jobAdapter = moshi.adapter(JobApplicationItem::class.java)
    private val backupAdapter = moshi.adapter(CvoraBackupBundle::class.java)

    private val database: CvoraDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            CvoraDatabase::class.java,
            "cvora_local_db"
        ).build()
    }

    private val dao: CvoraDao get() = database.cvoraDao()

    private object Keys {
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_RESUME_LANGUAGE = stringPreferencesKey("default_resume_language")
        val DEFAULT_PAPER_SIZE = stringPreferencesKey("default_paper_size")
        val DEFAULT_EXPORT_FORMAT = stringPreferencesKey("default_export_format")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val CLOUD_SYNC_CONSENT = booleanPreferencesKey("cloud_sync_consent")
        val PREMIUM_UNLOCKED = booleanPreferencesKey("premium_unlocked")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            appLanguage = prefs[Keys.APP_LANGUAGE] ?: "en",
            themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] } ?: ThemeMode.SYSTEM,
            defaultResumeLanguage = prefs[Keys.DEFAULT_RESUME_LANGUAGE] ?: "en",
            defaultPaperSize = PaperSize.entries.firstOrNull { it.name == prefs[Keys.DEFAULT_PAPER_SIZE] } ?: PaperSize.A4,
            defaultExportFormat = ExportFormat.entries.firstOrNull { it.name == prefs[Keys.DEFAULT_EXPORT_FORMAT] } ?: ExportFormat.PDF,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK] ?: false,
            cloudSyncConsentGiven = prefs[Keys.CLOUD_SYNC_CONSENT] ?: false,
            isPremiumUnlocked = prefs[Keys.PREMIUM_UNLOCKED] ?: false
        )
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        context.settingsDataStore.edit { prefs ->
            val current = settingsFlow.first()
            val updated = transform(current)
            prefs[Keys.APP_LANGUAGE] = updated.appLanguage
            prefs[Keys.THEME_MODE] = updated.themeMode.name
            prefs[Keys.DEFAULT_RESUME_LANGUAGE] = updated.defaultResumeLanguage
            prefs[Keys.DEFAULT_PAPER_SIZE] = updated.defaultPaperSize.name
            prefs[Keys.DEFAULT_EXPORT_FORMAT] = updated.defaultExportFormat.name
            prefs[Keys.NOTIFICATIONS_ENABLED] = updated.notificationsEnabled
            prefs[Keys.BIOMETRIC_LOCK] = updated.biometricLockEnabled
            prefs[Keys.CLOUD_SYNC_CONSENT] = updated.cloudSyncConsentGiven
            prefs[Keys.PREMIUM_UNLOCKED] = updated.isPremiumUnlocked
        }
    }

    val resumesFlow: Flow<List<CvDocument>> = dao.observeAllResumes().map { list ->
        list.mapNotNull { entity ->
            runCatching { cvAdapter.fromJson(entity.payloadJson) }.getOrNull()
        }
    }

    val coverLettersFlow: Flow<List<CoverLetterDocument>> = dao.observeAllCoverLetters().map { list ->
        list.mapNotNull { entity ->
            runCatching { clAdapter.fromJson(entity.payloadJson) }.getOrNull()
        }
    }

    val foldersFlow: Flow<List<DocumentFolder>> = dao.observeFolders().map { list ->
        list.map { DocumentFolder(id = it.id, name = it.name, colorHex = it.colorHex, createdAt = it.createdAt) }
    }

    val jobApplicationsFlow: Flow<List<JobApplicationItem>> = dao.observeJobApplications().map { list ->
        list.mapNotNull { entity ->
            runCatching { jobAdapter.fromJson(entity.payloadJson) }.getOrNull()
        }
    }

    suspend fun saveResume(cv: CvDocument) {
        val updated = cv.copy(updatedAt = System.currentTimeMillis())
        val json = cvAdapter.toJson(updated)
        dao.upsertResume(
            ResumeEntity(
                id = updated.id,
                title = updated.title,
                folderId = updated.folderId,
                isFavorite = updated.isFavorite,
                isDeleted = updated.isDeleted,
                deletedAt = updated.deletedAt,
                updatedAt = updated.updatedAt,
                payloadJson = json
            )
        )
    }

    suspend fun getResume(id: String): CvDocument? {
        val entity = dao.getResumeById(id) ?: return null
        return runCatching { cvAdapter.fromJson(entity.payloadJson) }.getOrNull()
    }

    suspend fun moveResumeToTrash(cv: CvDocument) {
        saveResume(cv.copy(isDeleted = true, deletedAt = System.currentTimeMillis()))
    }

    suspend fun restoreResume(cv: CvDocument) {
        saveResume(cv.copy(isDeleted = false, deletedAt = null))
    }

    suspend fun deleteResumeForever(id: String) {
        dao.deleteResumePermanently(id)
    }

    suspend fun saveCoverLetter(cl: CoverLetterDocument) {
        val updated = cl.copy(updatedAt = System.currentTimeMillis())
        val json = clAdapter.toJson(updated)
        dao.upsertCoverLetter(
            CoverLetterEntity(
                id = updated.id,
                title = updated.title,
                folderId = updated.folderId,
                isFavorite = updated.isFavorite,
                isDeleted = updated.isDeleted,
                deletedAt = updated.deletedAt,
                updatedAt = updated.updatedAt,
                payloadJson = json
            )
        )
    }

    suspend fun moveCoverLetterToTrash(cl: CoverLetterDocument) {
        saveCoverLetter(cl.copy(isDeleted = true, deletedAt = System.currentTimeMillis()))
    }

    suspend fun restoreCoverLetter(cl: CoverLetterDocument) {
        saveCoverLetter(cl.copy(isDeleted = false, deletedAt = null))
    }

    suspend fun deleteCoverLetterForever(id: String) {
        dao.deleteCoverLetterPermanently(id)
    }

    suspend fun saveFolder(folder: DocumentFolder) {
        dao.upsertFolder(
            FolderEntity(
                id = folder.id,
                name = folder.name,
                colorHex = folder.colorHex,
                createdAt = folder.createdAt
            )
        )
    }

    suspend fun deleteFolder(id: String) {
        dao.deleteFolder(id)
    }

    suspend fun saveJobApplication(job: JobApplicationItem) {
        val updated = job.copy(updatedAt = System.currentTimeMillis())
        dao.upsertJobApplication(
            JobApplicationEntity(
                id = updated.id,
                company = updated.company,
                roleTitle = updated.roleTitle,
                status = updated.status.name,
                updatedAt = updated.updatedAt,
                payloadJson = jobAdapter.toJson(updated)
            )
        )
    }

    suspend fun deleteJobApplication(id: String) {
        dao.deleteJobApplication(id)
    }

    suspend fun exportBackupJson(): String {
        val bundle = CvoraBackupBundle(
            version = 1,
            exportedAt = System.currentTimeMillis(),
            resumes = resumesFlow.first(),
            coverLetters = coverLettersFlow.first(),
            folders = foldersFlow.first(),
            jobApplications = jobApplicationsFlow.first()
        )
        return backupAdapter.toJson(bundle)
    }

    suspend fun importBackupJson(json: String): Result<Int> = runCatching {
        val bundle = backupAdapter.fromJson(json) ?: error("Invalid backup file format.")
        var count = 0
        bundle.folders.forEach { saveFolder(it); count++ }
        bundle.resumes.forEach { saveResume(it); count++ }
        bundle.coverLetters.forEach { saveCoverLetter(it); count++ }
        bundle.jobApplications.forEach { saveJobApplication(it); count++ }
        count
    }

    suspend fun deleteAllPersonalData() {
        dao.clearAllResumes()
        dao.clearAllCoverLetters()
        dao.clearAllFolders()
        dao.clearAllJobApplications()
    }
}
