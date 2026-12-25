package com.medcore.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medcore.app.data.DocumentEntity
import com.medcore.app.data.StudyTag
import com.medcore.app.ui.components.TagPill
import com.medcore.app.ui.theme.MedCoreColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DocumentViewerScreen(
    document: DocumentEntity,
    subjectName: String?,
    onBack: () -> Unit,
    onToggleBookmark: (DocumentEntity) -> Unit,
    onToggleTag: (DocumentEntity, StudyTag) -> Unit,
    onSaveAnnotation: (DocumentEntity, String, String) -> Unit
) {
    var highlight by remember(document.id) { mutableStateOf(document.highlightSummary) }
    var notes by remember(document.id) { mutableStateOf(document.annotationNotes) }
    var savedNotice by remember(document.id) { mutableStateOf(false) }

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
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MedCoreColors.Surface)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MedCoreColors.TextPrimary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MedCoreColors.TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = listOfNotNull(document.parsedFileType.label, subjectName, document.fileName).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MedCoreColors.TextSecondary,
                    maxLines = 1
                )
            }
            IconButton(onClick = { onToggleBookmark(document) }) {
                Icon(
                    imageVector = if (document.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (document.isBookmarked) "Remove bookmark" else "Bookmark",
                    tint = if (document.isBookmarked) MedCoreColors.TagHighYield else MedCoreColors.TextSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Study tags toggle row
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Study tags",
                    style = MaterialTheme.typography.labelMedium,
                    color = MedCoreColors.TextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudyTag.entries.forEach { tag ->
                        TagPill(
                            tag = tag,
                            selected = tag in document.tags,
                            onClick = { onToggleTag(document, tag) }
                        )
                    }
                }
            }

            // Offline extracted / OCR preview block
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MedCoreColors.Surface,
                border = BorderStroke(1.dp, MedCoreColors.Border)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Indexed content (OCR & text)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MedCoreColors.AccentBlue
                    )
                    Text(
                        text = document.ocrText.ifBlank { "No extracted OCR text yet. Run on-device ML Kit OCR after attaching a scanned page." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MedCoreColors.TextPrimary
                    )
                }
            }

            // Highlight field
            OutlinedTextField(
                value = highlight,
                onValueChange = {
                    highlight = it
                    savedNotice = false
                },
                label = { Text("Key highlight") },
                placeholder = { Text("Paste or summarize the high-yield takeaway…") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MedCoreColors.TagHighYield,
                    unfocusedBorderColor = MedCoreColors.Border,
                    focusedTextColor = MedCoreColors.TextPrimary,
                    unfocusedTextColor = MedCoreColors.TextPrimary,
                    focusedLabelColor = MedCoreColors.TagHighYield,
                    unfocusedLabelColor = MedCoreColors.TextSecondary
                ),
                minLines = 2
            )

            // Annotation notes field
            OutlinedTextField(
                value = notes,
                onValueChange = {
                    notes = it
                    savedNotice = false
                },
                label = { Text("Annotations & viva notes") },
                placeholder = { Text("Add margin notes, mnemonics, or exam questions…") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MedCoreColors.AccentBlue,
                    unfocusedBorderColor = MedCoreColors.Border,
                    focusedTextColor = MedCoreColors.TextPrimary,
                    unfocusedTextColor = MedCoreColors.TextPrimary,
                    focusedLabelColor = MedCoreColors.AccentBlue,
                    unfocusedLabelColor = MedCoreColors.TextSecondary
                ),
                minLines = 4
            )

            Button(
                onClick = {
                    onSaveAnnotation(document, highlight, notes)
                    savedNotice = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MedCoreColors.AccentBlue,
                    contentColor = MedCoreColors.Background
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = if (savedNotice) "Saved offline" else "Save highlights & notes",
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
