package com.medcore.app

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.medcore.app.data.DocumentEntity
import com.medcore.app.data.FileType
import com.medcore.app.data.MedCoreRepository
import com.medcore.app.data.StudyTag
import com.medcore.app.data.SubjectEntity
import com.medcore.app.data.TopicEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface MedCoreRoute {
    data object Home : MedCoreRoute
    data object Search : MedCoreRoute
    data class SubjectFolder(val subjectId: String, val fromLibrary: Boolean = false) : MedCoreRoute
    data object Library : MedCoreRoute
    data object Inbox : MedCoreRoute
    data class Viewer(val documentId: String, val returnRoute: MedCoreRoute = Home) : MedCoreRoute
}

@OptIn(ExperimentalCoroutinesApi::class)
class MedCoreViewModel(
    private val repository: MedCoreRepository
) : ViewModel() {

    private val _route = MutableStateFlow<MedCoreRoute>(MedCoreRoute.Home)
    val route: StateFlow<MedCoreRoute> = _route

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _activeSearchTags = MutableStateFlow<Set<StudyTag>>(emptySet())
    val activeSearchTags: StateFlow<Set<StudyTag>> = _activeSearchTags

    private val _showImportSheet = MutableStateFlow(false)
    val showImportSheet: StateFlow<Boolean> = _showImportSheet

    private val _reducedMotionOverride = MutableStateFlow<Boolean?>(null)
    val reducedMotionOverride: StateFlow<Boolean?> = _reducedMotionOverride

    val coreSubjects: StateFlow<List<SubjectEntity>> = repository.coreSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val librarySubjects: StateFlow<List<SubjectEntity>> = repository.librarySubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val allSubjects: StateFlow<List<SubjectEntity>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filedDocuments: StateFlow<List<DocumentEntity>> = repository.filedDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val recentDocuments: StateFlow<List<DocumentEntity>> = repository.recentDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val inboxDocuments: StateFlow<List<DocumentEntity>> = repository.inboxDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val inboxCount: StateFlow<Int> = repository.inboxCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val allTopics: StateFlow<List<TopicEntity>> = allSubjects.flatMapLatest { subjects ->
        if (subjects.isEmpty()) {
            MutableStateFlow(emptyList())
        } else {
            combine(subjects.map { repository.topicsForSubject(it.id) }) { arrays ->
                arrays.flatMap { it }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val searchResults: StateFlow<List<DocumentEntity>> =
        combine(_searchQuery, _activeSearchTags) { q, tags -> q to tags }
            .flatMapLatest { (q, tags) -> repository.search(q, tags) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun navigate(target: MedCoreRoute) {
        _route.value = target
    }

    fun navigateBack() {
        _route.value = when (val current = _route.value) {
            is MedCoreRoute.Home -> MedCoreRoute.Home
            is MedCoreRoute.Search -> MedCoreRoute.Home
            is MedCoreRoute.Library -> MedCoreRoute.Home
            is MedCoreRoute.Inbox -> MedCoreRoute.Home
            is MedCoreRoute.SubjectFolder -> if (current.fromLibrary) MedCoreRoute.Library else MedCoreRoute.Home
            is MedCoreRoute.Viewer -> current.returnRoute
        }
    }

    fun openDocument(doc: DocumentEntity) {
        val current = _route.value
        viewModelScope.launch { repository.markOpened(doc) }
        _route.value = MedCoreRoute.Viewer(documentId = doc.id, returnRoute = current)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSearchTag(tag: StudyTag) {
        val next = _activeSearchTags.value.toMutableSet().apply {
            if (!add(tag)) remove(tag)
        }
        _activeSearchTags.value = next
    }

    fun setImportSheetVisible(visible: Boolean) {
        _showImportSheet.value = visible
    }

    fun toggleReducedMotion(currentEffective: Boolean) {
        _reducedMotionOverride.value = !currentEffective
    }

    fun confirmInboxFiling(doc: DocumentEntity, subjectId: String, topicId: String?) {
        viewModelScope.launch {
            repository.confirmInboxFiling(doc, subjectId, topicId)
        }
    }

    fun discardDocument(doc: DocumentEntity) {
        viewModelScope.launch {
            repository.discardDocument(doc.id)
        }
    }

    fun toggleBookmark(doc: DocumentEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(doc)
        }
    }

    fun toggleTag(doc: DocumentEntity, tag: StudyTag) {
        viewModelScope.launch {
            repository.toggleTag(doc, tag)
        }
    }

    fun saveAnnotation(doc: DocumentEntity, highlight: String, notes: String) {
        viewModelScope.launch {
            repository.saveAnnotation(doc, highlight, notes)
        }
    }

    fun importSharedUri(uri: Uri, fileName: String, mimeType: String, sourceApp: String) {
        viewModelScope.launch {
            repository.importSharedFile(
                fileName = fileName,
                mimeType = mimeType,
                uri = uri,
                sourceApp = sourceApp
            )
            _route.value = MedCoreRoute.Inbox
        }
    }

    fun simulateWhatsAppShare() {
        viewModelScope.launch {
            repository.simulateQuickImport(
                title = "Staphylococcus vs Streptococcus Lab Sheet",
                fileName = "WA_Micro_Gram_Pos_Lab.pdf",
                fileType = FileType.PDF,
                ocrSnippet = "Catalase positive Staphylococcus aureus is coagulase positive. Optochin sensitive Streptococcus pneumoniae.",
                sourceApp = "WhatsApp"
            )
            _route.value = MedCoreRoute.Inbox
        }
    }

    fun simulateDuplicateImport() {
        viewModelScope.launch {
            repository.simulateQuickImport(
                title = "Cholinergic & Anticholinergic Drugs (resend)",
                fileName = "TG_ANS_Cholinergics_Copy.pdf",
                fileType = FileType.PDF,
                ocrSnippet = "Atropine blocks muscarinic receptors competitively.",
                sourceApp = "Telegram",
                forceDuplicateOfHash = "sha256_ans_cholinergics_001"
            )
            _route.value = MedCoreRoute.Inbox
        }
    }

    fun observeDocument(id: String) = repository.observeDocument(id)
    fun topicsForSubject(id: String) = repository.topicsForSubject(id)
    fun documentsForSubject(id: String) = repository.documentsForSubject(id)

    class Factory(private val repository: MedCoreRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MedCoreViewModel(repository) as T
        }
    }
}
