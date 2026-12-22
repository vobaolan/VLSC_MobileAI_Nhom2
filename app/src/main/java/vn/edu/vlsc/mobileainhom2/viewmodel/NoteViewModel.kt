package vn.edu.vlsc.mobileainhom2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import vn.edu.vlsc.mobileainhom2.data.local.AppDatabase
import vn.edu.vlsc.mobileainhom2.data.local.NoteEntity
import vn.edu.vlsc.mobileainhom2.repository.AiRepository
import vn.edu.vlsc.mobileainhom2.repository.AiResult
import vn.edu.vlsc.mobileainhom2.repository.NoteRepository

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Success(val summary: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val noteRepository = NoteRepository(AppDatabase.getInstance(application).noteDao())
    private val aiRepository = AiRepository()

    val notes: StateFlow<List<NoteEntity>> = noteRepository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    fun addNote(title: String, content: String) {
        if (title.isBlank() && content.isBlank()) return
        viewModelScope.launch {
            noteRepository.insert(NoteEntity(title = title.trim(), content = content.trim()))
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            noteRepository.delete(note)
        }
    }

    fun summarizeNoteWithAi(note: NoteEntity) {
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            when (val result = aiRepository.summarizeNote("${note.title}\n${note.content}")) {
                is AiResult.Success -> {
                    noteRepository.update(note.copy(aiSummary = result.text))
                    _aiState.value = AiUiState.Success(result.text)
                }
                is AiResult.Error -> {
                    _aiState.value = AiUiState.Error(result.message)
                }
            }
        }
    }
}
