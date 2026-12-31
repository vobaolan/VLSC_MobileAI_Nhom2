package vn.edu.vlsc.mobileainhom2.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import vn.edu.vlsc.mobileainhom2.R
import vn.edu.vlsc.mobileainhom2.data.local.NoteEntity
import vn.edu.vlsc.mobileainhom2.databinding.ItemNoteBinding

class NoteAdapter(
    private val onNoteClick: (NoteEntity) -> Unit,
    private val onSummarizeClick: (NoteEntity) -> Unit,
    private val onLongClick: (NoteEntity) -> Unit
) : ListAdapter<NoteEntity, NoteAdapter.NoteViewHolder>(DiffCallback) {

    inner class NoteViewHolder(private val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(note: NoteEntity) {
            val ctx = binding.root.context
            binding.tvTitle.text = note.title.ifBlank { ctx.getString(R.string.untitled_note) }
            binding.tvContent.text = note.content
            if (note.aiSummary.isNotBlank()) {
                binding.tvAiSummary.visibility = View.VISIBLE
                binding.tvAiSummary.text = "${ctx.getString(R.string.ai_result_title)}\n${note.aiSummary}"
            } else {
                binding.tvAiSummary.visibility = View.GONE
            }
            binding.root.setOnClickListener { onNoteClick(note) }
            binding.btnDetail.setOnClickListener { onNoteClick(note) }
            binding.btnSummarize.setOnClickListener { onSummarizeClick(note) }
            binding.root.setOnLongClickListener {
                onLongClick(note)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<NoteEntity>() {
        override fun areItemsTheSame(oldItem: NoteEntity, newItem: NoteEntity) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: NoteEntity, newItem: NoteEntity) = oldItem == newItem
    }
}
