package com.medcore.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.medcore.app.data.DocumentEntity
import com.medcore.app.data.StudyTag
import com.medcore.app.data.SubjectEntity
import com.medcore.app.ui.components.DocumentRowCard
import com.medcore.app.ui.components.TagPill
import com.medcore.app.ui.theme.MedCoreColors
import com.medcore.app.ui.theme.MedCoreShapes
import com.medcore.app.ui.theme.MotionTokens
import kotlinx.coroutines.delay

/**
 * Full-screen search morph modeled after 21ar/open-ui Google AI Mode (1851038948).
 * - Preserves the search pill container and query/caret across layout changes.
 * - Staggers tag filter pills independently of the input field so typing is never blocked.
 * - Honors reduced motion by skipping stagger and vertical travel.
 */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    activeTags: Set<StudyTag>,
    onToggleTag: (StudyTag) -> Unit,
    results: List<DocumentEntity>,
    allSubjects: List<SubjectEntity>,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onDocumentTap: (DocumentEntity) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val focusRequester = remember { FocusRequester() }
    val subjectMap = remember(allSubjects) { allSubjects.associateBy { it.id } }
    var pillsVisible by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(Unit) {
        // Focus input after morph settles or immediately for reduced motion
        if (!reducedMotion) delay(120)
        runCatching { focusRequester.requestFocus() }
        pillsVisible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedCoreColors.Background)
            .imePadding()
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp && event.key == Key.Escape) {
                    onBack()
                    true
                } else {
                    false
                }
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        with(sharedTransitionScope) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .sharedBounds(
                        sharedContentState = rememberSharedContentState(key = "search_pill"),
                        animatedVisibilityScope = animatedVisibilityScope,
                        boundsTransform = MotionTokens.searchBoundsTransform(reducedMotion),
                        resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                    ),
                shape = RoundedCornerShape(MedCoreShapes.SearchPillRadius),
                color = MedCoreColors.SurfaceElevated,
                border = BorderStroke(1.5.dp, MedCoreColors.AccentBlue.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MedCoreColors.TextPrimary
                        )
                    }

                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MedCoreColors.AccentBlue,
                        modifier = Modifier
                            .size(18.dp)
                            .sharedElement(
                                state = rememberSharedContentState(key = "search_icon"),
                                animatedVisibilityScope = animatedVisibilityScope,
                                boundsTransform = MotionTokens.searchBoundsTransform(reducedMotion)
                            )
                    )

                    Spacer(modifier = Modifier.size(8.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search filenames, topics or OCR text…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MedCoreColors.TextSecondary
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MedCoreColors.TextPrimary
                            ),
                            cursorBrush = SolidColor(MedCoreColors.AccentBlue),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { results.firstOrNull()?.let(onDocumentTap) }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    }

                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = MedCoreColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Staggered study tag pills
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudyTag.entries.forEachIndexed { idx, tag ->
                AnimatedVisibility(
                    visible = pillsVisible,
                    enter = if (reducedMotion) {
                        fadeIn(tween(MotionTokens.ReducedFadeMs))
                    } else {
                        fadeIn(
                            tween(
                                durationMillis = 160,
                                delayMillis = idx * MotionTokens.PillStaggerStepMs
                            )
                        ) + slideInVertically(
                            initialOffsetY = { it / 2 },
                            animationSpec = tween(
                                durationMillis = 180,
                                delayMillis = idx * MotionTokens.PillStaggerStepMs
                            )
                        )
                    }
                ) {
                    TagPill(
                        tag = tag,
                        selected = tag in activeTags,
                        onClick = { onToggleTag(tag) }
                    )
                }
            }
        }

        Text(
            text = if (results.isEmpty()) "No matching files" else "${results.size} match${if (results.size == 1) "" else "es"} (includes scanned OCR text)",
            style = MaterialTheme.typography.labelMedium,
            color = MedCoreColors.TextSecondary
        )

        if (results.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Try searching \"atropine\", \"rigor\", \"MRSA\" or \"IgE\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MedCoreColors.TextMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Room FTS4 searches inside titles, notes & OCR pages offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MedCoreColors.TextMuted
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(results, key = { it.id }) { doc ->
                    val subject = doc.subjectId?.let { subjectMap[it] }
                    DocumentRowCard(
                        document = doc,
                        subjectName = subject?.name ?: if (doc.isInbox) "Inbox" else null,
                        subjectAccent = subject?.let { Color(it.accentHex) } ?: MedCoreColors.WarningAmber,
                        showOcrSnippet = true,
                        onClick = { onDocumentTap(doc) }
                    )
                }
            }
        }
    }
}
