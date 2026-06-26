package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val fullName: String,
    val phoneNumber: String,
    val emailAddress: String,
    val company: String = "",
    val notes: String = "",
    val photoUrl: String? = null,
    val category: String = "All", // "Work", "Family", "Friends"
    val isFavorite: Boolean = false,
    val lastContacted: Long? = null
)
