package com.example.notetakingapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notetakingapp.model.Note
import com.example.notetakingapp.repository.NoteRepository
import kotlinx.coroutines.launch

class NoteViewModel(app: Application, private val noteRepository: NoteRepository) : AndroidViewModel(app) {

    fun addNote(note: Note)= run { //Using Coroutines to perform database operations off the main thread
        viewModelScope.launch {
            noteRepository.insertNote(note)
        }
    }
    fun updateNote(note: Note){
        viewModelScope.launch {
            noteRepository.updateNote(note)
        }

    }
    fun getAllNotes() = noteRepository.getAllNotes()
    fun searchNotes(query: String?) = noteRepository.searchNotes(query)

    fun deleteNote(note: Note){
        viewModelScope.launch {
            noteRepository.deleteNote(note)
        }
    }



}