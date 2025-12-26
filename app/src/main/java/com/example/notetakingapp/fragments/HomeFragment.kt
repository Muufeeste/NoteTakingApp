package com.example.notetakingapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.view.ViewGroup
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.navigation.findNavController
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.notetakingapp.MainActivity

import com.example.notetakingapp.R
import com.example.notetakingapp.adapter.NoteAdapter
import com.example.notetakingapp.databinding.FragmentHomeBinding
import com.example.notetakingapp.model.Note
import com.example.notetakingapp.util.LocaleHelper
import com.example.notetakingapp.viewmodel.NoteViewModel

class HomeFragment : Fragment(), SearchView.OnQueryTextListener, SearchView.OnCloseListener {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var notesViewModel: NoteViewModel
    private lateinit var noteAdapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        notesViewModel = (requireActivity() as MainActivity).notesViewModel

        // Use MenuHost/MenuProvider instead of deprecated fragment menu APIs
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.home_menu, menu)
                val mMenuSearch = menu.findItem(R.id.menu_search).actionView as SearchView
                mMenuSearch.isSubmitButtonEnabled = true
                mMenuSearch.setOnQueryTextListener(this@HomeFragment)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.menu_lang -> {
                        showLanguageDialog()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        setUpRecyclerView()
        binding.fabAddNote.setOnClickListener{
            it.findNavController().navigate(R.id.action_homeFragment_to_newNoteFragment)

        }

    }

    private fun showLanguageDialog() {
        val options = arrayOf("English", "Somali")
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.lang_change))
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        // English
                        LocaleHelper.setLocale(requireContext(), "en")
                        requireActivity().recreate()
                    }
                    1 -> {
                        // Somali
                        LocaleHelper.setLocale(requireContext(), "so")
                        requireActivity().recreate()
                    }
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun setUpRecyclerView(){
        noteAdapter= NoteAdapter()
        binding.recyclerView.apply {
           layoutManager=StaggeredGridLayoutManager(2,StaggeredGridLayoutManager.VERTICAL)
             setHasFixedSize(true)
            adapter = noteAdapter

        }
        notesViewModel.getAllNotes().observe(viewLifecycleOwner){ notes->
            noteAdapter.differ.submitList(notes)
            updateUI(notes.size)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // SearchView callbacks
    override fun onQueryTextSubmit(query: String?): Boolean {
        searchNotes(query)
        return true
    }

    override fun onQueryTextChange(newText: String?): Boolean {
        if(newText !=null){
            searchNotes(newText)
        }
        return true
    }
   private fun searchNotes(query: String?) {
        // pass raw query; repository already applies wildcards
        notesViewModel.searchNotes(query).observe(viewLifecycleOwner) { list ->
            noteAdapter.differ.submitList(list)
            updateUI(list?.size ?: 0)
        }
    }

    override fun onClose(): Boolean {
        notesViewModel.getAllNotes().observe(viewLifecycleOwner) { notes ->
            noteAdapter.differ.submitList(notes)
            updateUI(notes.size)
        }
        return true
    }

    private fun updateUI(size: Int) {
        if (size > 0) {
            binding.cardView.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE
        } else {
            binding.cardView.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
        }
    }
 }
