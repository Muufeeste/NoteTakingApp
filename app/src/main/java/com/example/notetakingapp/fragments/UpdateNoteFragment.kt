package com.example.notetakingapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.navigation.findNavController
import androidx.navigation.fragment.navArgs
import com.example.notetakingapp.MainActivity
import com.example.notetakingapp.R
import com.example.notetakingapp.databinding.FragmentUpdateNoteBinding
import com.example.notetakingapp.model.Note
import com.example.notetakingapp.viewmodel.NoteViewModel

/**
 * A simple [Fragment] subclass.
 * UpdateNoteFragment for editing an existing note.
 */
class UpdateNoteFragment : Fragment(R.layout.fragment_update_note) {
    private var _binding: FragmentUpdateNoteBinding? = null
    private val binding get() = _binding!!
    private lateinit var notesViewModel: NoteViewModel
    private lateinit var currentNote: Note
    //Since the update fragment receives data, we need to use navArgs to retrieve the passed arguments
    private val args: UpdateNoteFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // no-op: menu handled via MenuHost in onViewCreated


    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentUpdateNoteBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        notesViewModel = (requireActivity() as MainActivity).notesViewModel
        currentNote= args.note!!
        binding.etNoteBodyUpdate.setText(currentNote.noteBody)
        binding.etNoteTitleUpdate.setText(currentNote.noteTitle)
        ///if the user uodates the note and clicks the save icon
        binding.fabDone.setOnClickListener {
            val title = binding.etNoteTitleUpdate.text.toString().trim()
            val body = binding.etNoteBodyUpdate.text.toString().trim()
            if (title.isNotEmpty()) {
                val note = Note(currentNote.id, title, body)
                // persist the update
                notesViewModel.updateNote(note)
                view.findNavController().navigate(
                    R.id.action_updateNoteFragment_to_homeFragment
                )
            } else {
                Toast.makeText(context, getString(R.string.title_empty), Toast.LENGTH_LONG).show()
            }
        }

        // Use MenuHost/MenuProvider instead of deprecated fragment menu APIs
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_update_note, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.menu_delete -> {
                        deleteNote()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }
    private fun deleteNote(){
        activity?.let {
            AlertDialog.Builder(it).apply{
                setTitle(getString(R.string.delete_note))
                setMessage(getString(R.string.delete_confirmation))
                setPositiveButton(getString(R.string.yes)){_,_ ->
                    notesViewModel.deleteNote(currentNote)
                    Toast.makeText(context, getString(R.string.note_deleted), Toast.LENGTH_LONG).show()
                    view?.findNavController()?.navigate(
                        R.id.action_updateNoteFragment_to_homeFragment
                    )
                }
                setNegativeButton(getString(R.string.cancel),null).create().show()


                }
            }
        }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    }
