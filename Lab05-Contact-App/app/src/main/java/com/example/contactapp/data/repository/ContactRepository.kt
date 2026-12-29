package com.example.contactapp.data.repository

import androidx.lifecycle.LiveData
import com.example.contactapp.data.dao.ContactDao
import com.example.contactapp.data.entity.Contact
import com.example.contactapp.utils.ContactValidator

class ContactRepository(private val dao: ContactDao) {
    val allContacts: LiveData<List<Contact>> = dao.getAllContacts()

    fun getById(id: Int): LiveData<Contact?> = dao.getById(id)

    fun searchContacts(query: String): LiveData<List<Contact>> = dao.searchContacts(query)

    suspend fun insert(contact: Contact): Long = dao.insert(contact)

    suspend fun update(contact: Contact): Int = dao.update(contact)

    suspend fun delete(contact: Contact): Int = dao.delete(contact)

    suspend fun updateFavorite(id: Int, isFavorite: Boolean) = dao.updateFavorite(id, isFavorite)

    suspend fun findDuplicateByPhone(phoneNumber: String, excludeId: Int = 0): Contact? {
        val exact = dao.findByPhoneNumber(phoneNumber, excludeId)
        if (exact != null) return exact
        // Compare normalized digits so "090 123 4567" and "090-123-4567" match as duplicates
        val normalized = ContactValidator.normalizePhoneForDuplicateCheck(phoneNumber)
        if (normalized.isEmpty()) return null
        return dao.getAllContactsSnapshot(excludeId).firstOrNull {
            ContactValidator.normalizePhoneForDuplicateCheck(it.phoneNumber) == normalized
        }
    }

    suspend fun getCount(): Int = dao.getCount()
}
