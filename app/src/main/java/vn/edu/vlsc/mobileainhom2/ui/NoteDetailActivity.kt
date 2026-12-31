package vn.edu.vlsc.mobileainhom2.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import vn.edu.vlsc.mobileainhom2.R
import vn.edu.vlsc.mobileainhom2.data.local.NoteEntity
import vn.edu.vlsc.mobileainhom2.databinding.ActivityNoteDetailBinding
import vn.edu.vlsc.mobileainhom2.repository.AiMode
import vn.edu.vlsc.mobileainhom2.viewmodel.AiUiState
import vn.edu.vlsc.mobileainhom2.viewmodel.NoteViewModel

class NoteDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoteDetailBinding
    private val viewModel: NoteViewModel by viewModels()
    private var currentNote: NoteEntity? = null
    private var fieldsInitialized = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityNoteDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val noteId = intent.getLongExtra(EXTRA_NOTE_ID, -1L)
        if (noteId == -1L) {
            finish()
            return
        }

        if (savedInstanceState == null) {
            viewModel.loadNoteById(noteId)
        } else {
            fieldsInitialized = true
        }

        binding.btnBack.setOnClickListener { finish() }

        binding.btnSaveNote.setOnClickListener {
            val base = currentNote ?: return@setOnClickListener
            val newTitle = binding.etDetailTitle.text?.toString().orEmpty().trim()
            val newContent = binding.etDetailContent.text?.toString().orEmpty().trim()
            if (newTitle.isBlank() && newContent.isBlank()) {
                Toast.makeText(this, R.string.msg_empty_input, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.updateNote(base.copy(title = newTitle, content = newContent))
            Toast.makeText(this, R.string.msg_note_updated, Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.btnDeleteNote.setOnClickListener {
            val base = currentNote ?: return@setOnClickListener
            viewModel.deleteNote(base)
            Toast.makeText(this, R.string.msg_note_deleted, Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.btnAiSummarize.setOnClickListener { runAi(AiMode.SUMMARIZE) }
        binding.btnAiExplain.setOnClickListener { runAi(AiMode.EXPLAIN) }
        binding.btnAiQuiz.setOnClickListener { runAi(AiMode.QUIZ) }

        observeState()
    }

    private fun runAi(mode: AiMode) {
        val base = currentNote ?: return
        val updatedDraft = base.copy(
            title = binding.etDetailTitle.text?.toString().orEmpty().trim(),
            content = binding.etDetailContent.text?.toString().orEmpty().trim()
        )
        viewModel.analyzeNoteWithAi(updatedDraft, mode)
    }

    private fun setAiButtonsEnabled(enabled: Boolean) {
        binding.btnAiSummarize.isEnabled = enabled
        binding.btnAiExplain.isEnabled = enabled
        binding.btnAiQuiz.isEnabled = enabled
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.selectedNote.collect { note ->
                        if (note != null) {
                            currentNote = note
                            if (!fieldsInitialized) {
                                binding.etDetailTitle.setText(note.title)
                                binding.etDetailContent.setText(note.content)
                                fieldsInitialized = true
                            }
                            if (note.aiSummary.isNotBlank()) {
                                binding.tvDetailAiResult.text = note.aiSummary
                            }
                        }
                    }
                }
                launch {
                    viewModel.aiState.collect { state ->
                        when (state) {
                            is AiUiState.Idle -> {
                                binding.progressDetail.visibility = View.GONE
                                setAiButtonsEnabled(true)
                            }
                            is AiUiState.Loading -> {
                                binding.progressDetail.visibility = View.VISIBLE
                                setAiButtonsEnabled(false)
                                binding.tvDetailAiResult.setText(R.string.ai_status_loading)
                            }
                            is AiUiState.Success -> {
                                binding.progressDetail.visibility = View.GONE
                                setAiButtonsEnabled(true)
                                binding.tvDetailAiResult.text = state.resultText
                            }
                            is AiUiState.Error -> {
                                binding.progressDetail.visibility = View.GONE
                                setAiButtonsEnabled(true)
                                binding.tvDetailAiResult.text = state.message
                            }
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_NOTE_ID = "extra_note_id"
    }
}
