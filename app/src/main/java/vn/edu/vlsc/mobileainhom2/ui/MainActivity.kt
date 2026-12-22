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
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import vn.edu.vlsc.mobileainhom2.databinding.ActivityMainBinding
import vn.edu.vlsc.mobileainhom2.viewmodel.AiUiState
import vn.edu.vlsc.mobileainhom2.viewmodel.NoteViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: NoteViewModel by viewModels()
    private lateinit var adapter: NoteAdapter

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
            onSummarizeClick = { note -> viewModel.summarizeNoteWithAi(note) },
            onLongClick = { note ->
                viewModel.deleteNote(note)
                Toast.makeText(this, "Đã xóa ghi chú", Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter

        binding.btnAddNote.setOnClickListener {
            val title = binding.etTitle.text?.toString().orEmpty()
            val content = binding.etContent.text?.toString().orEmpty()
            if (title.isBlank() && content.isBlank()) {
                Toast.makeText(this, "Vui lòng nhập tiêu đề hoặc nội dung", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.addNote(title, content)
            binding.etTitle.text?.clear()
            binding.etContent.text?.clear()
        }

        observeState()
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.notes.collect { list ->
                        adapter.submitList(list)
                        binding.tvNoteCount.text = "Tổng số ghi chú: ${list.size}"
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
                                binding.tvAiStatus.text = "Đang gọi Gemini AI tóm tắt..."
                            }
                            is AiUiState.Success -> {
                                binding.progressBar.visibility = View.GONE
                                binding.tvAiStatus.text = "AI đã tóm tắt xong và lưu vào Room DB."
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
