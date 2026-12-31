package vn.edu.vlsc.mobileainhom2.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import vn.edu.vlsc.mobileainhom2.R
import vn.edu.vlsc.mobileainhom2.databinding.ActivityMainBinding
import vn.edu.vlsc.mobileainhom2.viewmodel.AiUiState
import vn.edu.vlsc.mobileainhom2.viewmodel.NoteViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: NoteViewModel by viewModels()
    private lateinit var adapter: NoteAdapter

    private val ocrLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val scannedText = result.data?.getStringExtra(OcrScanActivity.EXTRA_SCANNED_TEXT).orEmpty()
            if (scannedText.isNotBlank()) {
                val existing = binding.etContent.text?.toString().orEmpty()
                val combined = if (existing.isBlank()) scannedText else "$existing\n$scannedText"
                binding.etContent.setText(combined)
                Toast.makeText(this, R.string.msg_ocr_filled, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        adapter = NoteAdapter(
            onNoteClick = { note ->
                val intent = Intent(this, NoteDetailActivity::class.java).apply {
                    putExtra(NoteDetailActivity.EXTRA_NOTE_ID, note.id)
                }
                startActivity(intent)
            },
            onSummarizeClick = { note -> viewModel.summarizeNoteWithAi(note) },
            onLongClick = { note ->
                viewModel.deleteNote(note)
                Toast.makeText(this, R.string.msg_note_deleted, Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter

        binding.btnAddNote.setOnClickListener {
            val title = binding.etTitle.text?.toString().orEmpty()
            val content = binding.etContent.text?.toString().orEmpty()
            if (title.isBlank() && content.isBlank()) {
                Toast.makeText(this, R.string.msg_empty_input, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.addNote(title, content)
            binding.etTitle.text?.clear()
            binding.etContent.text?.clear()
            Toast.makeText(this, R.string.msg_note_added, Toast.LENGTH_SHORT).show()
        }

        binding.btnScanOcr.setOnClickListener {
            ocrLauncher.launch(Intent(this, OcrScanActivity::class.java))
        }

        observeState()
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.notes.collect { list ->
                        adapter.submitList(list)
                        binding.tvNoteCount.text = getString(R.string.note_count_format, list.size)
                    }
                }
                launch {
                    viewModel.aiState.collect { state ->
                        when (state) {
                            is AiUiState.Idle -> {
                                binding.progressBar.visibility = View.GONE
                            }
                            is AiUiState.Loading -> {
                                binding.progressBar.visibility = View.VISIBLE
                                binding.tvAiStatus.setText(R.string.ai_status_loading)
                            }
                            is AiUiState.Success -> {
                                binding.progressBar.visibility = View.GONE
                                binding.tvAiStatus.setText(R.string.ai_status_saved)
                            }
                            is AiUiState.Error -> {
                                binding.progressBar.visibility = View.GONE
                                binding.tvAiStatus.text = state.message
                            }
                        }
                    }
                }
            }
        }
    }
}
