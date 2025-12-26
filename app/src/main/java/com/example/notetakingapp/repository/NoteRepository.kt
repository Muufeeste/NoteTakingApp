package com.example.notetakingapp.repository

import androidx.lifecycle.LiveData
import com.example.notetakingapp.database.NoteDatabase
import com.example.notetakingapp.model.Note
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NoteRepository(db: NoteDatabase) {
    private val noteDao = db.getNoteDao()

    suspend fun insertNote(note: Note): Long = withContext(Dispatchers.IO) {
        noteDao.insertNote(note)
    }

    suspend fun updateNote(note: Note): Int = withContext(Dispatchers.IO) {
        noteDao.updateNote(note)
    }

    suspend fun deleteNote(note: Note): Int = withContext(Dispatchers.IO) {
        noteDao.deleteNote(note)
    }

    fun getAllNotes(): LiveData<List<Note>> = noteDao.getAllNotes()

    fun searchNotes(query: String?): LiveData<List<Note>> {
        return if (query.isNullOrBlank()) noteDao.getAllNotes()
        else noteDao.searchNotes("%" + query + "%")
    }
}