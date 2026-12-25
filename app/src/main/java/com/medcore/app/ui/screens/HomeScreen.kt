package com.medcore.app.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.LocalLibrary
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.unit.dp
import com.medcore.app.data.DocumentEntity
import com.medcore.app.data.StudyTag
import com.medcore.app.data.SubjectEntity
import com.medcore.app.ui.components.DocumentRowCard
import com.medcore.app.ui.components.SmallCounterBadge
import com.medcore.app.ui.components.SubjectFolderCard
import com.medcore.app.ui.theme.MedCoreColors
import com.medcore.app.ui.theme.MedCoreShapes
import com.medcore.app.ui.theme.MotionTokens

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun HomeScreen(
    coreSubjects: List<SubjectEntity>,
    allSubjects: List<SubjectEntity>,
    filedDocuments: List<DocumentEntity>,
    recentDocuments: List<DocumentEntity>,
    inboxCount: Int,
    searchQuery: String,
    reducedMotion: Boolean,
    onToggleReducedMotion: () -> Unit,
    onSearchTap: () -> Unit,
    onSubjectTap: (SubjectEntity) -> Unit,
    onImportTap: () -> Unit,
    onLibraryTap: () -> Unit,
    onInboxTap: () -> Unit,
    onDocumentTap: (DocumentEntity) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val subjectMap = remember(allSubjects) { allSubjects.associateBy { it.id } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "MedCore",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MedCoreColors.TextPrimary
                    )
                    Text(
                        text = "Offline study vault",
                        style = MaterialTheme.typography.bodySmall,
                        color = MedCoreColors.TextSecondary
                    )
                }

                // Reduced motion toggle for accessibility & testing
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onToggleReducedMotion)
                        .semantics {
                            role = Role.Switch
                            contentDescription = if (reducedMotion) "Reduced motion on" else "Reduced motion off"
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = if (reducedMotion) MedCoreColors.AccentBlue.copy(alpha = 0.18f) else MedCoreColors.Surface,
                    border = BorderStroke(
                        1.dp,
                        if (reducedMotion) MedCoreColors.AccentBlue else MedCoreColors.Border
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccessibilityNew,
                            contentDescription = null,
                            tint = if (reducedMotion) MedCoreColors.AccentBlue else MedCoreColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (reducedMotion) "Still" else "Motion",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (reducedMotion) MedCoreColors.AccentBlue else MedCoreColors.TextSecondary
                        )
                    }
                }
            }
        }

        // Anchored search pill (21ar/open-ui Google AI Mode 1851038948)
        item {
            val searchInteraction = remember { MutableInteractionSource() }
            val isFocused by searchInteraction.collectIsFocusedAsState()

            with(sharedTransitionScope) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .sharedBounds(
                            sharedContentState = rememberSharedContentState(key = "search_pill"),
                            animatedVisibilityScope = animatedVisibilityScope,
                            boundsTransform = MotionTokens.searchBoundsTransform(reducedMotion),
                            resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                        )
                        .clip(RoundedCornerShape(MedCoreShapes.SearchPillRadius))
                        .focusable(interactionSource = searchInteraction)
                        .onKeyEvent { event ->
                            if (event.type == KeyEventType.KeyUp &&
                                (event.key == Key.Enter || event.key == Key.Spacebar)
                            ) {
                                onSearchTap()
                                true
                            } else {
                                false
                            }
                        }
                        .clickable(
                            interactionSource = searchInteraction,
                            indication = null,
                            onClick = onSearchTap
                        )
                        .semantics {
                            role = Role.Button
                            contentDescription = "Search all files, including OCR text"
                        },
                    shape = RoundedCornerShape(MedCoreShapes.SearchPillRadius),
                    color = MedCoreColors.SurfaceElevated,
                    border = BorderStroke(
                        width = if (isFocused) 1.5.dp else 1.dp,
                        color = if (isFocused) MedCoreColors.AccentBlue else MedCoreColors.Border
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MedCoreColors.AccentBlue,
                            modifier = Modifier
                                .size(20.dp)
                                .sharedElement(
                                    state = rememberSharedContentState(key = "search_icon"),
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    boundsTransform = MotionTokens.searchBoundsTransform(reducedMotion)
                                )
                        )
                        Text(
                            text = if (searchQuery.isBlank()) "Search all files" else searchQuery,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (searchQuery.isBlank()) MedCoreColors.TextSecondary else MedCoreColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "OCR",
                            style = MaterialTheme.typography.labelSmall,
                            color = MedCoreColors.TextMuted
                        )
                    }
                }
            }
        }

        // 2x2 Core Subject Folders Grid (21ar/open-ui Trackables 1925098757)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val rows = coreSubjects.chunked(2)
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { subject ->
                            val subjectDocs = filedDocuments.filter { it.subjectId == subject.id }
                            val highYield = subjectDocs.count { StudyTag.HIGH_YIELD in it.tags }
                            SubjectFolderCard(
                                subject = subject,
                                fileCount = subjectDocs.size,
                                highYieldCount = highYield,
                                reducedMotion = reducedMotion,
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                                onClick = { onSubjectTap(subject) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Quick Actions Bar: Recent · Import · Library · Inbox
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionPill(
                    icon = Icons.Rounded.Add,
                    label = "Import",
                    tint = MedCoreColors.AccentBlue,
                    onClick = onImportTap,
                    modifier = Modifier.weight(1f)
                )
                QuickActionPill(
                    icon = Icons.Rounded.Inbox,
                    label = "Inbox",
                    tint = if (inboxCount > 0) MedCoreColors.WarningAmber else MedCoreColors.TextSecondary,
                    badgeCount = inboxCount,
                    onClick = onInboxTap,
                    modifier = Modifier.weight(1f)
                )
                QuickActionPill(
                    icon = Icons.Rounded.LocalLibrary,
                    label = "Library",
                    tint = MedCoreColors.TextSecondary,
                    onClick = onLibraryTap,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Recent Files header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MedCoreColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Recent files",
                    style = MaterialTheme.typography.titleMedium,
                    color = MedCoreColors.TextPrimary
                )
            }
        }

        items(recentDocuments, key = { it.id }) { doc ->
            val subject = doc.subjectId?.let { subjectMap[it] }
            DocumentRowCard(
                document = doc,
                subjectName = subject?.name,
                subjectAccent = subject?.let { Color(it.accentHex) } ?: MedCoreColors.AccentBlue,
                onClick = { onDocumentTap(doc) }
            )
        }
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .semantics { role = Role.Button },
        shape = RoundedCornerShape(16.dp),
        color = MedCoreColors.Surface,
        border = BorderStroke(1.dp, MedCoreColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MedCoreColors.TextPrimary,
                fontWeight = FontWeight.Medium
            )
            if (badgeCount > 0) {
                Spacer(modifier = Modifier.width(5.dp))
                SmallCounterBadge(count = badgeCount, color = MedCoreColors.WarningAmber)
            }
        }
    }
}
