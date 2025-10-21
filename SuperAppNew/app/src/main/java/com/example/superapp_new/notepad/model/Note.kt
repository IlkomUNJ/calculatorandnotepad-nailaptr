package com.example.superapp_new.notepad.model

import java.util.Date

data class Note(
    val id: String,
    val title: String,
    val content: String,
    val createdAt: Date,
    val modifiedAt: Date
)
