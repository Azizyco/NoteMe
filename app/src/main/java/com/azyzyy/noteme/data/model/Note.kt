package com.azyzyy.noteme.data.model

data class Note(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val isCompleted: Boolean = false,
    val reminderTime: Long? = null,
    val userId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)
