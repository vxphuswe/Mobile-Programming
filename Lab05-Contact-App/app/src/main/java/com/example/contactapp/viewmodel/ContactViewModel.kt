package com.example.contactapp.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.contactapp.data.entity.Contact
import com.example.contactapp.data.repository.ContactRepository
import com.example.contactapp.utils.CameraHelper
import com.example.contactapp.utils.ContactValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SortOption(val label: String) {
    NAME_ASC("Name (A → Z)"),
    NAME_DESC("Name (Z → A)"),
    FAVORITES_FIRST("Favorites first"),
    NEWEST_FIRST("Newest first")
}

data class ContactStats(
    val total: Int = 0,
    val favorites: Int = 0,
    val withAvatar: Int = 0
)

sealed class OperationEvent {
    data class Saved(val id: Long) : OperationEvent()
    data object Updated : OperationEvent()
    data object Deleted : OperationEvent()
    data class DuplicateFound(val existingName: String, val existingPhone: String) : OperationEvent()
    data class Error(val message: String) : OperationEvent()
}

class ContactViewModel(private val repository: ContactRepository) : ViewModel() {

    private val _searchQuery = MutableLiveData("")
    val searchQuery: LiveData<String> = _searchQuery

    private val _favoritesOnly = MutableLiveData(false)
    val favoritesOnly: LiveData<Boolean> = _favoritesOnly

    private val _selectedGroup = MutableLiveData<String?>(null)
    val selectedGroup: LiveData<String?> = _selectedGroup

    private val _sortOption = MutableLiveData(SortOption.NAME_ASC)
    val sortOption: LiveData<SortOption> = _sortOption

    private val _isSaving = MutableLiveData(false)
    val isSaving: LiveData<Boolean> = _isSaving

    private val _operationEvent = MutableLiveData<OperationEvent?>(null)
    val operationEvent: LiveData<OperationEvent?> = _operationEvent

    val allContacts: LiveData<List<Contact>> = repository.allContacts

    val stats: LiveData<ContactStats> = allContacts.map { list ->
        ContactStats(
            total = list.size,
            favorites = list.count { it.isFavorite },
            withAvatar = list.count { !it.avatarPath.isNullOrBlank() }
        )
    }

    private val rawSearchResults: LiveData<List<Contact>> = _searchQuery.switchMap { query ->
        if (query.isNullOrBlank()) repository.allContacts else repository.searchContacts(query.trim())
    }

    val contacts: LiveData<List<Contact>> = MediatorLiveData<List<Contact>>().apply {
        fun recompute() {
            val base = rawSearchResults.value.orEmpty()
            val favOnly = _favoritesOnly.value == true
            val group = _selectedGroup.value
            val sort = _sortOption.value ?: SortOption.NAME_ASC

            val filtered = base.filter { contact ->
                (!favOnly || contact.isFavorite) && (group == null || contact.groupName == group)
            }

            value = when (sort) {
                SortOption.NAME_ASC -> filtered.sortedBy { it.fullName.lowercase() }
                SortOption.NAME_DESC -> filtered.sortedByDescending { it.fullName.lowercase() }
                SortOption.FAVORITES_FIRST -> filtered.sortedWith(
                    compareByDescending<Contact> { it.isFavorite }.thenBy { it.fullName.lowercase() }
                )
                SortOption.NEWEST_FIRST -> filtered.sortedByDescending { it.id }
            }
        }

        addSource(rawSearchResults) { recompute() }
        addSource(_favoritesOnly) { recompute() }
        addSource(_selectedGroup) { recompute() }
        addSource(_sortOption) { recompute() }
    }

    fun getContactById(id: Int): LiveData<Contact?> = repository.getById(id)

    fun setSearchQuery(query: String) {
        if (_searchQuery.value != query) {
            _searchQuery.value = query
        }
    }

    fun toggleFavoritesOnly() {
        _favoritesOnly.value = !(_favoritesOnly.value ?: false)
    }

    fun setSelectedGroup(group: String?) {
        _selectedGroup.value = group
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun consumeOperationEvent() {
        _operationEvent.value = null
    }

    fun addContact(contact: Contact, ignoreDuplicate: Boolean = false) {
        if (_isSaving.value == true) return
        val cleaned = contact.copy(
            fullName = contact.fullName.trim(),
            phoneNumber = contact.phoneNumber.trim(),
            email = contact.email.trim(),
            address = contact.address.trim(),
            notes = contact.notes.trim()
        )
        val validation = ContactValidator.validate(cleaned.fullName, cleaned.phoneNumber, cleaned.email)
        if (!validation.isValid) {
            _operationEvent.value = OperationEvent.Error(
                validation.fullNameError ?: validation.phoneError ?: validation.emailError ?: "Invalid data."
            )
            return
        }

        _isSaving.value = true
        viewModelScope.launch {
            try {
                if (!ignoreDuplicate) {
                    val duplicate = withContext(Dispatchers.IO) {
                        repository.findDuplicateByPhone(cleaned.phoneNumber, excludeId = 0)
                    }
                    if (duplicate != null) {
                        _operationEvent.value = OperationEvent.DuplicateFound(
                            existingName = duplicate.fullName,
                            existingPhone = duplicate.phoneNumber
                        )
                        return@launch
                    }
                }
                val newId = withContext(Dispatchers.IO) { repository.insert(cleaned) }
                _operationEvent.value = OperationEvent.Saved(newId)
            } catch (e: Exception) {
                _operationEvent.value = OperationEvent.Error(e.message ?: "Failed to save contact.")
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun updateContact(
        contact: Contact,
        oldAvatarPathToDelete: String?,
        appContext: Context,
        ignoreDuplicate: Boolean = false
    ) {
        if (_isSaving.value == true) return
        val cleaned = contact.copy(
            fullName = contact.fullName.trim(),
            phoneNumber = contact.phoneNumber.trim(),
            email = contact.email.trim(),
            address = contact.address.trim(),
            notes = contact.notes.trim()
        )
        val validation = ContactValidator.validate(cleaned.fullName, cleaned.phoneNumber, cleaned.email)
        if (!validation.isValid) {
            _operationEvent.value = OperationEvent.Error(
                validation.fullNameError ?: validation.phoneError ?: validation.emailError ?: "Invalid data."
            )
            return
        }

        _isSaving.value = true
        val safeContext = appContext.applicationContext
        viewModelScope.launch {
            try {
                if (!ignoreDuplicate) {
                    val duplicate = withContext(Dispatchers.IO) {
                        repository.findDuplicateByPhone(cleaned.phoneNumber, excludeId = cleaned.id)
                    }
                    if (duplicate != null) {
                        _operationEvent.value = OperationEvent.DuplicateFound(
                            existingName = duplicate.fullName,
                            existingPhone = duplicate.phoneNumber
                        )
                        return@launch
                    }
                }
                withContext(Dispatchers.IO) {
                    repository.update(cleaned)
                    // Delete previous avatar only AFTER database update succeeds
                    if (!oldAvatarPathToDelete.isNullOrBlank() && oldAvatarPathToDelete != cleaned.avatarPath) {
                        CameraHelper.deleteAvatarFile(safeContext, oldAvatarPathToDelete)
                    }
                }
                _operationEvent.value = OperationEvent.Updated
            } catch (e: Exception) {
                _operationEvent.value = OperationEvent.Error(e.message ?: "Failed to update contact.")
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteContact(contact: Contact, appContext: Context) {
        if (_isSaving.value == true) return
        _isSaving.value = true
        val safeContext = appContext.applicationContext
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.delete(contact)
                    CameraHelper.deleteAvatarFile(safeContext, contact.avatarPath)
                }
                _operationEvent.value = OperationEvent.Deleted
            } catch (e: Exception) {
                _operationEvent.value = OperationEvent.Error(e.message ?: "Failed to delete contact.")
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun toggleFavorite(contact: Contact) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                repository.updateFavorite(contact.id, !contact.isFavorite)
            }
        }
    }

    fun seedSampleContacts() {
        viewModelScope.launch(Dispatchers.IO) {
            if (repository.getCount() > 0) return@launch
            val samples = listOf(
                Contact(
                    fullName = "Alex Nguyen",
                    phoneNumber = "0901110101",
                    email = "alex.nguyen@example.com",
                    address = "Da Nang",
                    notes = "Classmate",
                    isFavorite = true,
                    groupName = "Classmate"
                ),
                Contact(
                    fullName = "Anna Tran",
                    phoneNumber = "0901110102",
                    email = "anna.tran@example.com",
                    address = "Ho Chi Minh City",
                    notes = "Project partner",
                    isFavorite = true,
                    groupName = "Friends"
                ),
                Contact(
                    fullName = "David Le",
                    phoneNumber = "0901110103",
                    email = "david.le@example.com",
                    address = "Ha Noi",
                    notes = "Team lead",
                    isFavorite = false,
                    groupName = "Work"
                ),
                Contact(
                    fullName = "Linh Pham",
                    phoneNumber = "0901110104",
                    email = "linh.pham@example.com",
                    address = "Hue",
                    notes = "Older sister",
                    isFavorite = true,
                    groupName = "Family"
                ),
                Contact(
                    fullName = "Minh Hoang",
                    phoneNumber = "0901110105",
                    email = "minh.hoang@example.com",
                    address = "Da Nang",
                    notes = "Study group",
                    isFavorite = false,
                    groupName = "Classmate"
                )
            )
            samples.forEach { repository.insert(it) }
        }
    }
}

class ContactViewModelFactory(
    private val repository: ContactRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ContactViewModel::class.java)) {
            return ContactViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
