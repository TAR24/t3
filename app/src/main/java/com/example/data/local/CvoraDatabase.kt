package com.example.data.local

import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.RoomDatabase
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "resumes")
data class ResumeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val folderId: String?,
    val isFavorite: Boolean,
    val isDeleted: Boolean,
    val deletedAt: Long?,
    val updatedAt: Long,
    val payloadJson: String
)

@Entity(tableName = "cover_letters")
data class CoverLetterEntity(
    @PrimaryKey val id: String,
    val title: String,
    val folderId: String?,
    val isFavorite: Boolean,
    val isDeleted: Boolean,
    val deletedAt: Long?,
    val updatedAt: Long,
    val payloadJson: String
)

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorHex: String,
    val createdAt: Long
)

@Entity(tableName = "job_applications")
data class JobApplicationEntity(
    @PrimaryKey val id: String,
    val company: String,
    val roleTitle: String,
    val status: String,
    val updatedAt: Long,
    val payloadJson: String
)

@Dao
interface CvoraDao {
    @Query("SELECT * FROM resumes ORDER BY updatedAt DESC")
    fun observeAllResumes(): Flow<List<ResumeEntity>>

    @Query("SELECT * FROM resumes WHERE id = :id LIMIT 1")
    suspend fun getResumeById(id: String): ResumeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertResume(entity: ResumeEntity)

    @Query("DELETE FROM resumes WHERE id = :id")
    suspend fun deleteResumePermanently(id: String)

    @Query("DELETE FROM resumes")
    suspend fun clearAllResumes()

    @Query("SELECT * FROM cover_letters ORDER BY updatedAt DESC")
    fun observeAllCoverLetters(): Flow<List<CoverLetterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCoverLetter(entity: CoverLetterEntity)

    @Query("DELETE FROM cover_letters WHERE id = :id")
    suspend fun deleteCoverLetterPermanently(id: String)

    @Query("DELETE FROM cover_letters")
    suspend fun clearAllCoverLetters()

    @Query("SELECT * FROM folders ORDER BY createdAt ASC")
    fun observeFolders(): Flow<List<FolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(entity: FolderEntity)

    @Query("DELETE FROM folders WHERE id = :id")
    suspend fun deleteFolder(id: String)

    @Query("DELETE FROM folders")
    suspend fun clearAllFolders()

    @Query("SELECT * FROM job_applications ORDER BY updatedAt DESC")
    fun observeJobApplications(): Flow<List<JobApplicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJobApplication(entity: JobApplicationEntity)

    @Query("DELETE FROM job_applications WHERE id = :id")
    suspend fun deleteJobApplication(id: String)

    @Query("DELETE FROM job_applications")
    suspend fun clearAllJobApplications()
}

@Database(
    entities = [ResumeEntity::class, CoverLetterEntity::class, FolderEntity::class, JobApplicationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CvoraDatabase : RoomDatabase() {
    abstract fun cvoraDao(): CvoraDao
}
