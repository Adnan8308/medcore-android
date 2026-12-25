package com.medcore.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medcore.app.data.DocumentEntity
import com.medcore.app.data.SubjectEntity
import com.medcore.app.data.TopicEntity
import com.medcore.app.ui.theme.MedCoreColors
import kotlin.math.roundToInt

@Composable
fun InboxScreen(
    inboxDocuments: List<DocumentEntity>,
    allSubjects: List<SubjectEntity>,
    allTopics: List<TopicEntity>,
    onBack: () -> Unit,
    onConfirmFiling: (DocumentEntity, String, String?) -> Unit,
    onDiscard: (DocumentEntity) -> Unit,
    onOpenPreview: (DocumentEntity) -> Unit
) {
    val subjectMap = remember(allSubjects) { allSubjects.associateBy { it.id } }
    val topicMap = remember(allTopics) { allTopics.associateBy { it.id } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedCoreColors.Background)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp && event.key == Key.Escape) {
                    onBack()
                    true
                } else {
                    false
                }
            }
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to home",
                    tint = MedCoreColors.TextPrimary
                )
            }
            Column {
                Text(
                    text = "Inbox",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MedCoreColors.TextPrimary
                )
                Text(
                    text = "Confirm auto-sorted files before filing",
                    style = MaterialTheme.typography.bodySmall,
                    color = MedCoreColors.TextSecondary
                )
            }
        }

        if (inboxDocuments.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Inbox is all clear",
                        style = MaterialTheme.typography.titleMedium,
                        color = MedCoreColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Share any PDF, photo, slide or voice note from WhatsApp or Telegram.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MedCoreColors.TextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(inboxDocuments, key = { it.id }) { doc ->
                    InboxSuggestionCard(
                        document = doc,
                        allSubjects = allSubjects,
                        suggestedSubject = doc.suggestedSubjectId?.let { subjectMap[it] },
                        suggestedTopic = doc.suggestedTopicId?.let { topicMap[it] },
                        onConfirm = { subjectId, topicId ->
                            onConfirmFiling(doc, subjectId, topicId)
                        },
                        onDiscard = { onDiscard(doc) },
                        onPreview = { onOpenPreview(doc) }
                    )
                }
            }
        }
    }
}

@Composable
private fun InboxSuggestionCard(
    document: DocumentEntity,
    allSubjects: List<SubjectEntity>,
    suggestedSubject: SubjectEntity?,
    suggestedTopic: TopicEntity?,
    onConfirm: (String, String?) -> Unit,
    onDiscard: () -> Unit,
    onPreview: () -> Unit
) {
    var selectedSubjectId by remember(document.id) {
        mutableStateOf(document.suggestedSubjectId ?: allSubjects.firstOrNull()?.id ?: "pharma")
    }
    val chosenTopicId = if (selectedSubjectId == document.suggestedSubjectId) {
        document.suggestedTopicId
    } else {
        null
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MedCoreColors.Surface,
        border = BorderStroke(
            1.dp,
            if (document.duplicateOfId != null) MedCoreColors.WarningAmber.copy(alpha = 0.55f) else MedCoreColors.Border
        ),
        onClick = onPreview
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = document.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MedCoreColors.TextPrimary
                    )
                    Text(
                        text = "${document.parsedFileType.label} · via ${document.sourceApp}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MedCoreColors.TextSecondary
                    )
                }
                IconButton(onClick = onDiscard) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Discard file",
                        tint = MedCoreColors.TextMuted
                    )
                }
            }

            if (document.duplicateOfId != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MedCoreColors.WarningSurface)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = MedCoreColors.WarningAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Possible duplicate copy detected (matching SHA-256 hash).",
                        style = MaterialTheme.typography.labelMedium,
                        color = MedCoreColors.WarningAmber
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MedCoreColors.AccentBlue,
                    modifier = Modifier.size(16.dp)
                )
                val confidencePct = (document.suggestionConfidence * 100).roundToInt()
                val suggestionLabel = buildString {
                    append("Suggested: ")
                    append(suggestedSubject?.name ?: "Choose subject")
                    if (suggestedTopic != null) append(" → ${suggestedTopic.title}")
                    append(" ($confidencePct%)")
                }
                Text(
                    text = suggestionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MedCoreColors.AccentBlue
                )
            }

            if (document.suggestionReason.isNotBlank()) {
                Text(
                    text = document.suggestionReason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MedCoreColors.TextMuted
                )
            }

            // Override subject picker pills
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(allSubjects, key = { it.id }) { subject ->
                    val selected = subject.id == selectedSubjectId
                    val accent = Color(subject.accentHex)
                    Surface(
                        onClick = { selectedSubjectId = subject.id },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) accent.copy(alpha = 0.22f) else MedCoreColors.SurfaceElevated,
                        border = BorderStroke(1.dp, if (selected) accent else MedCoreColors.Border)
                    ) {
                        Text(
                            text = "${subject.emoji} ${subject.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) accent else MedCoreColors.TextSecondary,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onDiscard,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, MedCoreColors.Border)
                ) {
                    Text("Skip", color = MedCoreColors.TextSecondary)
                }
                Button(
                    onClick = { onConfirm(selectedSubjectId, chosenTopicId) },
                    modifier = Modifier.weight(1.6f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MedCoreColors.AccentBlue,
                        contentColor = MedCoreColors.Background
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Confirm & file", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
