package com.medcore.app.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.sp
import com.medcore.app.data.DocumentEntity
import com.medcore.app.data.StudyTag
import com.medcore.app.data.SubjectEntity
import com.medcore.app.data.TopicEntity
import com.medcore.app.ui.components.DocumentRowCard
import com.medcore.app.ui.components.TagPill
import com.medcore.app.ui.theme.MedCoreColors
import com.medcore.app.ui.theme.MotionTokens

/**
 * Full-screen destination morphed from SubjectFolderCard (Trackables 1925098757).
 * Keeps the card container, emoji badge, and subject title anchored across states.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SubjectFolderScreen(
    subject: SubjectEntity,
    topics: List<TopicEntity>,
    documents: List<DocumentEntity>,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onImportTap: () -> Unit,
    onDocumentTap: (DocumentEntity) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val accent = Color(subject.accentHex)
    var selectedTopicId by remember { mutableStateOf<String?>(null) }
    var selectedTag by remember { mutableStateOf<StudyTag?>(null) }

    val filteredDocs = remember(documents, selectedTopicId, selectedTag) {
        documents.filter { doc ->
            val topicOk = selectedTopicId == null || doc.topicId == selectedTopicId
            val tagOk = selectedTag == null || selectedTag!! in doc.tags
            topicOk && tagOk
        }
    }

    with(sharedTransitionScope) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(key = "subject_card_${subject.id}"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    boundsTransform = MotionTokens.cardBoundsTransform(reducedMotion),
                    resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                )
                .onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyUp && event.key == Key.Escape) {
                        onBack()
                        true
                    } else {
                        false
                    }
                },
            color = MedCoreColors.Background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Hero header preserving anchored emoji + title
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(accent.copy(alpha = 0.12f))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to folders",
                                tint = MedCoreColors.TextPrimary
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onImportTap),
                            shape = RoundedCornerShape(14.dp),
                            color = accent.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Add file",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .sharedElement(
                                    state = rememberSharedContentState(key = "subject_emoji_${subject.id}"),
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    boundsTransform = MotionTokens.cardBoundsTransform(reducedMotion)
                                )
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(accent.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = subject.emoji, fontSize = 26.sp)
                        }

                        Column {
                            Text(
                                text = subject.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MedCoreColors.TextPrimary,
                                modifier = Modifier.sharedElement(
                                    state = rememberSharedContentState(key = "subject_title_${subject.id}"),
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    boundsTransform = MotionTokens.cardBoundsTransform(reducedMotion)
                                )
                            )
                            Text(
                                text = "${documents.size} files · ${topics.size} chapters",
                                style = MaterialTheme.typography.bodySmall,
                                color = MedCoreColors.TextSecondary
                            )
                        }
                    }
                }

                // Topic chapters selector
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        TopicChip(
                            label = "All chapters",
                            selected = selectedTopicId == null,
                            accent = accent,
                            onClick = { selectedTopicId = null }
                        )
                    }
                    items(topics, key = { it.id }) { topic ->
                        TopicChip(
                            label = "Ch ${topic.chapterNumber} · ${topic.title}",
                            selected = selectedTopicId == topic.id,
                            accent = accent,
                            onClick = {
                                selectedTopicId = if (selectedTopicId == topic.id) null else topic.id
                            }
                        )
                    }
                }

                // Tag filter strip
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(StudyTag.entries) { tag ->
                        TagPill(
                            tag = tag,
                            selected = selectedTag == tag,
                            onClick = {
                                selectedTag = if (selectedTag == tag) null else tag
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (filteredDocs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No files in this chapter filter yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MedCoreColors.TextMuted
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredDocs, key = { it.id }) { doc ->
                            DocumentRowCard(
                                document = doc,
                                subjectName = topics.firstOrNull { it.id == doc.topicId }?.title,
                                subjectAccent = accent,
                                onClick = { onDocumentTap(doc) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else MedCoreColors.Surface,
        border = BorderStroke(1.dp, if (selected) accent else MedCoreColors.Border)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) accent else MedCoreColors.TextSecondary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
