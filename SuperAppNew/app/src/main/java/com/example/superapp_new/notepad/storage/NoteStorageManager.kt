package com.example.superapp_new.notepad.storage

import android.content.Context
import com.example.superapp_new.notepad.model.Note
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class NoteStorageManager(private val context: Context) {
    
    private val notesDir = File(context.filesDir, "notes")
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    
    init {
        if (!notesDir.exists()) {
            notesDir.mkdirs()
        }
    }
    
    suspend fun saveNote(note: Note): Boolean = withContext(Dispatchers.IO) {
        try {
            val file = File(notesDir, "${note.id}.txt")
            val content = "${note.title}\n---\n${note.content}\n---\n${dateFormat.format(note.createdAt)}\n---\n${dateFormat.format(note.modifiedAt)}"
            file.writeText(content)
            true
        } catch (e: Exception) {
            false
        }
    }
    
    suspend fun loadNotes(): List<Note> = withContext(Dispatchers.IO) {
        try {
            notesDir.listFiles()?.mapNotNull { file ->
                if (file.isFile && file.extension == "txt") {
                    try {
                        val content = file.readText()
                        val lines = content.split("\n---\n")
                        if (lines.size >= 4) {
                            Note(
                                id = file.nameWithoutExtension,
                                title = lines[0],
                                content = lines[1],
                                createdAt = dateFormat.parse(lines[2]) ?: Date(),
                                modifiedAt = dateFormat.parse(lines[3]) ?: Date()
                            )
                        } else null
                    } catch (e: Exception) {
                        null
                    }
                } else null
            }?.sortedByDescending { it.modifiedAt } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun deleteNote(noteId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val file = File(notesDir, "$noteId.txt")
            file.delete()
        } catch (e: Exception) {
            false
        }
    }
    
    suspend fun loadNote(noteId: String): Note? = withContext(Dispatchers.IO) {
        try {
            val file = File(notesDir, "$noteId.txt")
            if (file.exists()) {
                val content = file.readText()
                val lines = content.split("\n---\n")
                if (lines.size >= 4) {
                    Note(
                        id = noteId,
                        title = lines[0],
                        content = lines[1],
                        createdAt = dateFormat.parse(lines[2]) ?: Date(),
                        modifiedAt = dateFormat.parse(lines[3]) ?: Date()
                    )
                } else null
            } else null
        } catch (e: Exception) {
            null
        }
    }
}
