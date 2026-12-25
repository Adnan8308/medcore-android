package com.medcore.app.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class MedCoreRepository(
    private val context: Context,
    private val dao: MedCoreDao
) {
    val coreSubjects: Flow<List<SubjectEntity>> = dao.observeCoreSubjects()
    val librarySubjects: Flow<List<SubjectEntity>> = dao.observeLibrarySubjects()
    val allSubjects: Flow<List<SubjectEntity>> = dao.observeAllSubjects()
    val recentDocuments: Flow<List<DocumentEntity>> = dao.observeRecentDocuments(10)
    val filedDocuments: Flow<List<DocumentEntity>> = dao.observeFiledDocuments()
    val inboxDocuments: Flow<List<DocumentEntity>> = dao.observeInboxDocuments()
    val inboxCount: Flow<Int> = dao.observeInboxCount()

    fun topicsForSubject(subjectId: String): Flow<List<TopicEntity>> =
        dao.observeTopicsForSubject(subjectId)

    fun documentsForSubject(subjectId: String): Flow<List<DocumentEntity>> =
        dao.observeDocumentsForSubject(subjectId)

    fun observeDocument(id: String): Flow<DocumentEntity?> =
        dao.observeDocumentById(id)

    /**
     * Full-text search across title, fileName, OCR text, tags, and annotations.
     * Combines Room FTS4 query with optional tag filtering.
     */
    fun search(query: String, activeTags: Set<StudyTag>): Flow<List<DocumentEntity>> {
        val trimmed = query.trim()
        val baseFlow = if (trimmed.isEmpty()) {
            dao.observeAllDocuments()
        } else {
            val ftsToken = trimmed
                .replace("\"", " ")
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() }
                .joinToString(" ") { "$it*" }
            if (ftsToken.isBlank()) {
                dao.observeAllDocuments()
            } else {
                dao.searchDocumentsFts(ftsToken)
            }
        }

        return baseFlow.map { docs ->
            if (activeTags.isEmpty()) docs
            else docs.filter { doc -> activeTags.all { it in doc.tags } }
        }
    }

    suspend fun confirmInboxFiling(
        document: DocumentEntity,
        subjectId: String,
        topicId: String?
    ) {
        dao.updateDocument(
            document.copy(
                subjectId = subjectId,
                topicId = topicId,
                isInbox = false,
                lastOpenedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun discardDocument(documentId: String) {
        dao.deleteDocumentById(documentId)
    }

    suspend fun toggleBookmark(document: DocumentEntity) {
        dao.updateDocument(document.copy(isBookmarked = !document.isBookmarked))
    }

    suspend fun toggleTag(document: DocumentEntity, tag: StudyTag) {
        val next = document.tags.toMutableSet().apply {
            if (!add(tag)) remove(tag)
        }
        dao.updateDocument(document.copy(tagsCsv = StudyTag.toCsv(next)))
    }

    suspend fun saveAnnotation(document: DocumentEntity, highlight: String, notes: String) {
        dao.updateDocument(
            document.copy(
                highlightSummary = highlight.trim(),
                annotationNotes = notes.trim(),
                lastOpenedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun markOpened(document: DocumentEntity) {
        dao.updateDocument(document.copy(lastOpenedAt = System.currentTimeMillis()))
    }

    suspend fun importSharedFile(
        fileName: String,
        mimeType: String,
        uri: Uri,
        sourceApp: String,
        runOcr: Boolean = mimeType.startsWith("image/"),
        containsSensitivePhoto: Boolean = false
    ): DocumentEntity {
        val bytes = runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull()

        val hash = if (bytes != null) {
            OcrProcessor.computeSha256(bytes)
        } else {
            OcrProcessor.computeTextHash("$fileName|$uri")
        }

        val duplicate = dao.findDuplicateByHash(hash)
        val ocrText = if (runOcr) OcrProcessor.extractText(context, uri) else ""
        val title = fileName.substringBeforeLast('.').replace('_', ' ').ifBlank { "Imported file" }
        val fileType = when {
            mimeType.contains("pdf") -> FileType.PDF
            mimeType.contains("presentation") || fileName.endsWith(".ppt", true) || fileName.endsWith(".pptx", true) -> FileType.SLIDE
            mimeType.startsWith("image/") -> FileType.PHOTO
            mimeType.startsWith("audio/") -> FileType.VOICE_NOTE
            else -> FileType.PDF
        }

        val suggestion = AutoSorter.suggest(fileName, title, ocrText)

        val doc = DocumentEntity(
            id = "doc_${UUID.randomUUID()}",
            title = title,
            fileName = fileName,
            fileType = fileType.name,
            mimeType = mimeType,
            contentUri = uri.toString(),
            contentHash = hash,
            sizeBytes = bytes?.size?.toLong() ?: 0L,
            subjectId = null,
            topicId = null,
            ocrText = ocrText,
            isInbox = true,
            suggestedSubjectId = suggestion.subjectId,
            suggestedTopicId = suggestion.topicId,
            suggestionConfidence = suggestion.confidence,
            suggestionReason = suggestion.reason,
            duplicateOfId = duplicate?.id,
            sourceApp = sourceApp,
            containsSensitivePhoto = containsSensitivePhoto
        )
        dao.insertDocument(doc)
        return doc
    }

    suspend fun simulateQuickImport(
        title: String,
        fileName: String,
        fileType: FileType,
        ocrSnippet: String,
        sourceApp: String,
        forceDuplicateOfHash: String? = null
    ): DocumentEntity {
        val hash = forceDuplicateOfHash ?: OcrProcessor.computeTextHash("$fileName|$ocrSnippet|${System.nanoTime()}")
        val duplicate = dao.findDuplicateByHash(hash)
        val suggestion = AutoSorter.suggest(fileName, title, ocrSnippet)

        val doc = DocumentEntity(
            id = "doc_${UUID.randomUUID()}",
            title = title,
            fileName = fileName,
            fileType = fileType.name,
            mimeType = when (fileType) {
                FileType.PDF -> "application/pdf"
                FileType.SLIDE -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
                FileType.PHOTO -> "image/jpeg"
                FileType.VOICE_NOTE -> "audio/mp4"
            },
            contentUri = "local://imported/$fileName",
            contentHash = hash,
            sizeBytes = (420_000L..4_200_000L).random(),
            subjectId = null,
            topicId = null,
            ocrText = ocrSnippet,
            isInbox = true,
            suggestedSubjectId = suggestion.subjectId,
            suggestedTopicId = suggestion.topicId,
            suggestionConfidence = suggestion.confidence,
            suggestionReason = suggestion.reason,
            duplicateOfId = duplicate?.id,
            sourceApp = sourceApp
        )
        dao.insertDocument(doc)
        return doc
    }
}
