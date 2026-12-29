package com.example.contactapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val phoneNumber: String, // Stored as String to preserve leading zeros (e.g., 090...)
    val email: String = "",
    val address: String = "",
    val notes: String = "",
    val avatarPath: String? = null,
    val isFavorite: Boolean = false,
    val groupName: String = DEFAULT_GROUP
) {
    val initials: String
        get() {
            val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                parts.isEmpty() -> "?"
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> "${parts.first().first()}${parts.last().first()}".uppercase()
            }
        }

    companion object {
        const val DEFAULT_GROUP = "General"
        val GROUPS = listOf("General", "Family", "Friends", "Work", "Classmate")
    }
}
