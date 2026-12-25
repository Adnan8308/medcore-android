package com.medcore.app.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

enum class FileType(val label: String, val extensionHint: String) {
    PDF("PDF", "pdf"),
    SLIDE("Slide", "pptx"),
    PHOTO("Photo", "jpg"),
    VOICE_NOTE("Voice note", "m4a")
}

enum class StudyTag(val id: String, val label: String) {
    HIGH_YIELD("high-yield", "High-yield"),
    VIVA("viva", "Viva"),
    PAST_QUESTION("past-question", "Past question"),
    WEAK_TOPIC("weak-topic", "Weak topic");

    companion object {
        fun fromId(id: String): StudyTag? = entries.firstOrNull { it.id == id }

        fun parseCsv(csv: String): Set<StudyTag> =
            csv.split(",")
                .mapNotNull { fromId(it.trim()) }
                .toSet()

        fun toCsv(tags: Set<StudyTag>): String =
            tags.joinToString(",") { it.id }
    }
}

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val emoji: String,
    val subtitle: String,
    val accentHex: Long,
    val isCore: Boolean,
    val sortOrder: Int
)

@Entity(
    tableName = "topics",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId")]
)
data class TopicEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val chapterNumber: Int,
    val title: String,
    val sortOrder: Int
)

@Entity(
    tableName = "documents",
    indices = [
        Index("subjectId"),
        Index("topicId"),
        Index("contentHash"),
        Index("isInbox")
    ]
)
data class DocumentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val fileName: String,
    val fileType: String,
    val mimeType: String,
    val contentUri: String,
    val contentHash: String,
    val sizeBytes: Long,
    val subjectId: String?,
    val topicId: String?,
    val ocrText: String = "",
    val tagsCsv: String = "",
    val isInbox: Boolean = false,
    val suggestedSubjectId: String? = null,
    val suggestedTopicId: String? = null,
    val suggestionConfidence: Float = 0f,
    val suggestionReason: String = "",
    val duplicateOfId: String? = null,
    val sourceApp: String = "Local",
    val isBookmarked: Boolean = false,
    val highlightSummary: String = "",
    val annotationNotes: String = "",
    val containsSensitivePhoto: Boolean = false,
    val lastOpenedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
) {
    val parsedFileType: FileType
        get() = FileType.entries.firstOrNull { it.name == fileType } ?: FileType.PDF

    val tags: Set<StudyTag>
        get() = StudyTag.parseCsv(tagsCsv)
}

@Fts4(contentEntity = DocumentEntity::class)
@Entity(tableName = "documents_fts")
data class DocumentFtsEntity(
    @PrimaryKey @ColumnInfo(name = "rowid") val rowId: Int = 0,
    val title: String,
    val fileName: String,
    val ocrText: String,
    val tagsCsv: String,
    val annotationNotes: String
)
