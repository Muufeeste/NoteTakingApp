package com.example.notetakingapp.adapter
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.navigation.findNavController
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import com.example.notetakingapp.model.Note
import androidx.recyclerview.widget.RecyclerView
import com.example.notetakingapp.databinding.NoteLayoutBinding
import java.util.Random
import android.os.Bundle
import com.example.notetakingapp.R

class NoteAdapter: RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {
    class NoteViewHolder(val itemBinding: NoteLayoutBinding):
        RecyclerView.ViewHolder(itemBinding.root)
    private val differCallback = object : DiffUtil.ItemCallback<Note>()
    {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem.id == newItem.id && oldItem.noteTitle == newItem.noteTitle &&
                    oldItem.noteBody == newItem.noteBody
        }

        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem == newItem
        }

    }
    val differ = AsyncListDiffer(this,differCallback)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        return NoteViewHolder(
            NoteLayoutBinding.inflate(
                LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
           val currentNote= differ.currentList[position]
              holder.itemBinding.tvNoteTitle.text = currentNote.noteTitle
              holder.itemBinding.tvNoteBody.text = currentNote.noteBody
        val random= Random()
        val color= Color.argb(255,random.nextInt(256),
            random.nextInt(256),
            random.nextInt(256))
        holder .itemBinding.ibColor.setBackgroundColor(color)
        holder.itemView.setOnClickListener {
            // FIX: Safe Args (HomeFragmentDirections) not generated/available in this project,
            // navigate using action id and bundle containing the Parcelable Note instead.
            val bundle = Bundle().apply { putParcelable("note", currentNote) }
            it.findNavController().navigate(R.id.action_homeFragment_to_updateNoteFragment, bundle)


        }
}
    override fun getItemCount(): Int {
        return differ.currentList.size
    }

}