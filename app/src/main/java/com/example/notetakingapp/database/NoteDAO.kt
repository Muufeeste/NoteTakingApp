package com.example.notetakingapp.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.notetakingapp.model.Note

@Dao
interface NoteDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    // return Long for insert (rowId) so Room generates a clear signature
    // FIX: changed from 'suspend fun' to regular 'fun' to avoid KAPT/Room Continuation parameter issues
    fun insertNote(note: Note): Long
    @Update
    // return Int for number of rows updated
    // FIX: changed from 'suspend fun' to regular 'fun'
    fun updateNote(note: Note): Int
    @Delete
    // return Int for number of rows deleted
    // FIX: changed from 'suspend fun' to regular 'fun'
    fun deleteNote(note: Note): Int

    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getAllNotes(): LiveData<List<Note>>

    @Query("SELECT * FROM notes WHERE noteTitle LIKE :query OR noteBody LIKE :query ORDER BY id DESC")
    fun searchNotes(query: String): LiveData<List<Note>>
}