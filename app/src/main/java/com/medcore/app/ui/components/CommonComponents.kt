package com.medcore.app.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medcore.app.data.DocumentEntity
import com.medcore.app.data.FileType
import com.medcore.app.data.StudyTag
import com.medcore.app.data.SubjectEntity
import com.medcore.app.ui.theme.MedCoreColors
import com.medcore.app.ui.theme.MedCoreShapes
import com.medcore.app.ui.theme.MotionTokens

fun StudyTag.color(): Color = when (this) {
    StudyTag.HIGH_YIELD -> MedCoreColors.TagHighYield
    StudyTag.VIVA -> MedCoreColors.TagViva
    StudyTag.PAST_QUESTION -> MedCoreColors.TagPastQuestion
    StudyTag.WEAK_TOPIC -> MedCoreColors.TagWeakTopic
}

fun FileType.icon(): ImageVector = when (this) {
    FileType.PDF -> Icons.Rounded.Description
    FileType.SLIDE -> Icons.Rounded.Slideshow
    FileType.PHOTO -> Icons.Rounded.Image
    FileType.VOICE_NOTE -> Icons.Rounded.AudioFile
}

/**
 * 2x2 grid subject folder card modeled after 21ar/open-ui Trackables (1925098757).
 * Uses sharedBounds on the card container and sharedElement on emoji + title so the
 * tapped card morphs smoothly into the full-screen SubjectFolderScreen and back.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SubjectFolderCard(
    subject: SubjectEntity,
    fileCount: Int,
    highYieldCount: Int,
    reducedMotion: Boolean,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(subject.accentHex)
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val borderColor = if (isFocused) accent else accent.copy(alpha = 0.24f)
    val borderWidth = if (isFocused) 2.dp else 1.dp

    with(sharedTransitionScope) {
        Surface(
            modifier = modifier
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(key = "subject_card_${subject.id}"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    boundsTransform = MotionTokens.cardBoundsTransform(reducedMotion),
                    resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                )
                .clip(RoundedCornerShape(MedCoreShapes.CardRadius))
                .border(borderWidth, borderColor, RoundedCornerShape(MedCoreShapes.CardRadius))
                .focusable(interactionSource = interactionSource)
                .onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyUp &&
                        (event.key == Key.Enter || event.key == Key.Spacebar || event.key == Key.NumPadEnter)
                    ) {
                        onClick()
                        true
                    } else {
                        false
                    }
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .semantics {
                    role = Role.Button
                    contentDescription = "${subject.name} folder, $fileCount files, $highYieldCount high-yield"
                },
            shape = RoundedCornerShape(MedCoreShapes.CardRadius),
            color = MedCoreColors.Surface
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accent.copy(alpha = 0.08f))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .sharedElement(
                                    state = rememberSharedContentState(key = "subject_emoji_${subject.id}"),
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    boundsTransform = MotionTokens.cardBoundsTransform(reducedMotion)
                                )
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = subject.emoji, fontSize = 22.sp)
                        }

                        if (highYieldCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MedCoreColors.TagHighYield.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "$highYieldCount ★",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MedCoreColors.TagHighYield,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MedCoreColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.sharedElement(
                            state = rememberSharedContentState(key = "subject_title_${subject.id}"),
                            animatedVisibilityScope = animatedVisibilityScope,
                            boundsTransform = MotionTokens.cardBoundsTransform(reducedMotion)
                        )
                    )

                    Text(
                        text = subject.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MedCoreColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = if (fileCount == 1) "1 file" else "$fileCount files",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun TagPill(
    tag: StudyTag,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accent = tag.color()
    val container = if (selected) accent.copy(alpha = 0.22f) else accent.copy(alpha = 0.10f)
    val border = if (selected) accent else accent.copy(alpha = 0.28f)
    val clickMod = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(MedCoreShapes.ChipRadius))
            .then(clickMod),
        shape = RoundedCornerShape(MedCoreShapes.ChipRadius),
        color = container,
        border = BorderStroke(1.dp, border)
    ) {
        Text(
            text = tag.label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DocumentRowCard(
    document: DocumentEntity,
    subjectName: String? = null,
    subjectAccent: Color = MedCoreColors.AccentBlue,
    showOcrSnippet: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val borderColor = if (isFocused) subjectAccent else MedCoreColors.Border

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .focusable(interactionSource = interactionSource)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp &&
                    (event.key == Key.Enter || event.key == Key.Spacebar || event.key == Key.NumPadEnter)
                ) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MedCoreColors.Surface,
        border = BorderStroke(if (isFocused) 1.5.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(subjectAccent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = document.parsedFileType.icon(),
                    contentDescription = document.parsedFileType.label,
                    tint = subjectAccent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = document.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MedCoreColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (document.isBookmarked) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = "Bookmarked",
                            tint = MedCoreColors.TagHighYield,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                val metaParts = buildList {
                    add(document.parsedFileType.label)
                    if (subjectName != null) add(subjectName)
                    if (document.sourceApp != "Local") add("via ${document.sourceApp}")
                }
                Text(
                    text = metaParts.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MedCoreColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (showOcrSnippet && document.ocrText.isNotBlank()) {
                    Text(
                        text = document.ocrText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MedCoreColors.TextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (document.tags.isNotEmpty() || document.duplicateOfId != null) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        document.tags.forEach { tag -> TagPill(tag = tag) }
                        if (document.duplicateOfId != null) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MedCoreColors.WarningSurface)
                                    .border(1.dp, MedCoreColors.WarningAmber.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Duplicate detected",
                                    tint = MedCoreColors.WarningAmber,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Duplicate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MedCoreColors.WarningAmber
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmallCounterBadge(count: Int, color: Color = MedCoreColors.AccentBlue) {
    if (count <= 0) return
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color)
            .padding(horizontal = 6.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (count > 99) "99+" else count.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MedCoreColors.Background,
            fontWeight = FontWeight.Bold
        )
    }
}
