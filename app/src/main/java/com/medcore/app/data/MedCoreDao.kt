package com.medcore.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MedCoreDao {

    @Query("SELECT * FROM subjects WHERE isCore = 1 ORDER BY sortOrder ASC")
    fun observeCoreSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE isCore = 0 ORDER BY sortOrder ASC")
    fun observeLibrarySubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects ORDER BY sortOrder ASC")
    fun observeAllSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects")
    suspend fun getAllSubjectsOnce(): List<SubjectEntity>

    @Query("SELECT * FROM subjects WHERE id = :id LIMIT 1")
    suspend fun getSubjectById(id: String): SubjectEntity?

    @Query("SELECT * FROM topics WHERE subjectId = :subjectId ORDER BY chapterNumber ASC, sortOrder ASC")
    fun observeTopicsForSubject(subjectId: String): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics ORDER BY chapterNumber ASC, sortOrder ASC")
    suspend fun getAllTopicsOnce(): List<TopicEntity>

    @Query("SELECT * FROM documents WHERE isInbox = 0 ORDER BY lastOpenedAt DESC LIMIT :limit")
    fun observeRecentDocuments(limit: Int = 12): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE isInbox = 0")
    fun observeFiledDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE subjectId = :subjectId AND isInbox = 0 ORDER BY lastOpenedAt DESC")
    fun observeDocumentsForSubject(subjectId: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE isInbox = 1 ORDER BY createdAt DESC")
    fun observeInboxDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT COUNT(*) FROM documents WHERE isInbox = 1")
    fun observeInboxCount(): Flow<Int>

    @Query("SELECT * FROM documents WHERE id = :id LIMIT 1")
    fun observeDocumentById(id: String): Flow<DocumentEntity?>

    @Query("SELECT * FROM documents WHERE id = :id LIMIT 1")
    suspend fun getDocumentById(id: String): DocumentEntity?

    @Query("SELECT * FROM documents WHERE contentHash = :hash AND isInbox = 0 LIMIT 1")
    suspend fun findDuplicateByHash(hash: String): DocumentEntity?

    @Query(
        """
        SELECT d.* FROM documents d
        INNER JOIN documents_fts fts ON d.rowid = fts.rowid
        WHERE documents_fts MATCH :ftsQuery
        ORDER BY d.lastOpenedAt DESC
        """
    )
    fun searchDocumentsFts(ftsQuery: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents ORDER BY lastOpenedAt DESC")
    fun observeAllDocuments(): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<TopicEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: DocumentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocuments(documents: List<DocumentEntity>)

    @Update
    suspend fun updateDocument(document: DocumentEntity)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteDocumentById(id: String)

    @Query("SELECT COUNT(*) FROM subjects")
    suspend fun countSubjects(): Int
}
