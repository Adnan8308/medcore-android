package com.medcore.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medcore.app.ui.screens.DocumentViewerScreen
import com.medcore.app.ui.screens.HomeScreen
import com.medcore.app.ui.screens.ImportSheet
import com.medcore.app.ui.screens.InboxScreen
import com.medcore.app.ui.screens.LibraryScreen
import com.medcore.app.ui.screens.SearchScreen
import com.medcore.app.ui.screens.SubjectFolderScreen
import com.medcore.app.ui.theme.MedCoreColors
import com.medcore.app.ui.theme.MotionTokens
import com.medcore.app.ui.theme.rememberSystemReducedMotion

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MedCoreApp(
    viewModel: MedCoreViewModel,
    onPickLocalFile: () -> Unit
) {
    val route by viewModel.route.collectAsStateWithLifecycle()
    val coreSubjects by viewModel.coreSubjects.collectAsStateWithLifecycle()
    val librarySubjects by viewModel.librarySubjects.collectAsStateWithLifecycle()
    val allSubjects by viewModel.allSubjects.collectAsStateWithLifecycle()
    val allTopics by viewModel.allTopics.collectAsStateWithLifecycle()
    val filedDocuments by viewModel.filedDocuments.collectAsStateWithLifecycle()
    val recentDocuments by viewModel.recentDocuments.collectAsStateWithLifecycle()
    val inboxDocuments by viewModel.inboxDocuments.collectAsStateWithLifecycle()
    val inboxCount by viewModel.inboxCount.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activeSearchTags by viewModel.activeSearchTags.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val showImportSheet by viewModel.showImportSheet.collectAsStateWithLifecycle()
    val reducedOverride by viewModel.reducedMotionOverride.collectAsStateWithLifecycle()

    val systemReduced = rememberSystemReducedMotion()
    val reducedMotion = reducedOverride ?: systemReduced

    BackHandler(enabled = route !is MedCoreRoute.Home) {
        viewModel.navigateBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MedCoreColors.Background)
            .safeDrawingPadding()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when {
                        event.isCtrlPressed && event.key == Key.K -> {
                            viewModel.navigate(MedCoreRoute.Search)
                            true
                        }
                        event.key == Key.Slash && route is MedCoreRoute.Home -> {
                            viewModel.navigate(MedCoreRoute.Search)
                            true
                        }
                        event.key == Key.Escape && route !is MedCoreRoute.Home -> {
                            viewModel.navigateBack()
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
    ) {
        SharedTransitionLayout {
            AnimatedContent(
                targetState = route,
                label = "medcore_nav_morph",
                transitionSpec = {
                    val fade = MotionTokens.fadeSpec(reducedMotion)
                    fadeIn(animationSpec = fade) togetherWith fadeOut(animationSpec = fade)
                }
            ) { current ->
                when (current) {
                    is MedCoreRoute.Home -> HomeScreen(
                        coreSubjects = coreSubjects,
                        allSubjects = allSubjects,
                        filedDocuments = filedDocuments,
                        recentDocuments = recentDocuments,
                        inboxCount = inboxCount,
                        searchQuery = searchQuery,
                        reducedMotion = reducedMotion,
                        onToggleReducedMotion = { viewModel.toggleReducedMotion(reducedMotion) },
                        onSearchTap = { viewModel.navigate(MedCoreRoute.Search) },
                        onSubjectTap = { subject ->
                            viewModel.navigate(MedCoreRoute.SubjectFolder(subject.id, fromLibrary = false))
                        },
                        onImportTap = { viewModel.setImportSheetVisible(true) },
                        onLibraryTap = { viewModel.navigate(MedCoreRoute.Library) },
                        onInboxTap = { viewModel.navigate(MedCoreRoute.Inbox) },
                        onDocumentTap = { doc -> viewModel.openDocument(doc) },
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this
                    )

                    is MedCoreRoute.Search -> SearchScreen(
                        query = searchQuery,
                        onQueryChange = viewModel::updateSearchQuery,
                        activeTags = activeSearchTags,
                        onToggleTag = viewModel::toggleSearchTag,
                        results = searchResults,
                        allSubjects = allSubjects,
                        reducedMotion = reducedMotion,
                        onBack = { viewModel.navigateBack() },
                        onDocumentTap = { doc -> viewModel.openDocument(doc) },
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this
                    )

                    is MedCoreRoute.SubjectFolder -> {
                        val subject = allSubjects.firstOrNull { it.id == current.subjectId }
                        if (subject != null) {
                            val topics by viewModel.topicsForSubject(subject.id)
                                .collectAsStateWithLifecycle(initialValue = emptyList())
                            val docs by viewModel.documentsForSubject(subject.id)
                                .collectAsStateWithLifecycle(initialValue = emptyList())
                            SubjectFolderScreen(
                                subject = subject,
                                topics = topics,
                                documents = docs,
                                reducedMotion = reducedMotion,
                                onBack = { viewModel.navigateBack() },
                                onImportTap = { viewModel.setImportSheetVisible(true) },
                                onDocumentTap = { doc -> viewModel.openDocument(doc) },
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this
                            )
                        }
                    }

                    is MedCoreRoute.Library -> LibraryScreen(
                        librarySubjects = librarySubjects,
                        filedDocuments = filedDocuments,
                        reducedMotion = reducedMotion,
                        onBack = { viewModel.navigateBack() },
                        onSubjectTap = { subject ->
                            viewModel.navigate(MedCoreRoute.SubjectFolder(subject.id, fromLibrary = true))
                        },
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this
                    )

                    is MedCoreRoute.Inbox -> InboxScreen(
                        inboxDocuments = inboxDocuments,
                        allSubjects = allSubjects,
                        allTopics = allTopics,
                        onBack = { viewModel.navigateBack() },
                        onConfirmFiling = viewModel::confirmInboxFiling,
                        onDiscard = viewModel::discardDocument,
                        onOpenPreview = { doc -> viewModel.openDocument(doc) }
                    )

                    is MedCoreRoute.Viewer -> {
                        val doc by viewModel.observeDocument(current.documentId)
                            .collectAsStateWithLifecycle(initialValue = null)
                        val loadedDoc = doc
                        if (loadedDoc != null) {
                            DocumentViewerScreen(
                                document = loadedDoc,
                                subjectName = allSubjects.firstOrNull { it.id == loadedDoc.subjectId }?.name,
                                onBack = { viewModel.navigateBack() },
                                onToggleBookmark = viewModel::toggleBookmark,
                                onToggleTag = viewModel::toggleTag,
                                onSaveAnnotation = viewModel::saveAnnotation
                            )
                        }
                    }
                }
            }
        }
    }

    if (showImportSheet) {
        ImportSheet(
            onDismiss = { viewModel.setImportSheetVisible(false) },
            onPickLocalFile = onPickLocalFile,
            onSimulateWhatsAppShare = viewModel::simulateWhatsAppShare,
            onSimulateTelegramDuplicate = viewModel::simulateDuplicateImport
        )
    }
}
