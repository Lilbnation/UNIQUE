package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Contact
import com.example.data.ContactRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface Screen {
    object ContactsList : Screen
    data class ContactDetails(val contactId: Long) : Screen
    object AddContact : Screen
    data class EditContact(val contactId: Long) : Screen
}

sealed interface NavTab {
    object Contacts : NavTab
    object Favorites : NavTab
    object Recent : NavTab
}

class ContactViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ContactRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ContactRepository(database.contactDao())
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    private val _currentScreen = MutableStateFlow<Screen>(Screen.ContactsList)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _currentTab = MutableStateFlow<NavTab>(NavTab.Contacts)
    val currentTab: StateFlow<NavTab> = _currentTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val contactsList: StateFlow<List<Contact>> = combine(
        _currentTab,
        _searchQuery,
        _selectedCategory
    ) { tab, query, category ->
        Triple(tab, query, category)
    }.flatMapLatest { (tab, query, category) ->
        if (query.trim().isEmpty()) {
            repository.allContacts
        } else {
            repository.searchContacts(query)
        }
    }.combine(_currentTab) { list, tab ->
        val cat = _selectedCategory.value
        when (tab) {
            is NavTab.Favorites -> list.filter { it.isFavorite }
            is NavTab.Recent -> list.filter { it.lastContacted != null }.sortedByDescending { it.lastContacted }
            is NavTab.Contacts -> {
                if (cat == "All") list else list.filter { it.category.equals(cat, ignoreCase = true) }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun selectTab(tab: NavTab) {
        _currentTab.value = tab
        _searchQuery.value = ""
        _currentScreen.value = Screen.ContactsList
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateCategoryFilter(category: String) {
        _selectedCategory.value = category
    }

    fun getContactById(id: Long): StateFlow<Contact?> {
        val flow = MutableStateFlow<Contact?>(null)
        viewModelScope.launch {
            repository.getContactById(id).collect {
                flow.value = it
            }
        }
        return flow.asStateFlow()
    }

    fun toggleFavorite(contact: Contact) {
        viewModelScope.launch {
            repository.updateContact(contact.copy(isFavorite = !contact.isFavorite))
        }
    }

    fun recordContactAction(contact: Contact) {
        viewModelScope.launch {
            repository.updateContact(contact.copy(lastContacted = System.currentTimeMillis()))
        }
    }

    fun saveContact(
        fullName: String,
        phoneNumber: String,
        emailAddress: String,
        company: String,
        notes: String,
        photoUrl: String?,
        category: String,
        isEdit: Boolean,
        editId: Long = 0L
    ) {
        viewModelScope.launch {
            if (isEdit) {
                val existing = repository.getContactByIdSuspend(editId)
                if (existing != null) {
                    repository.updateContact(
                        existing.copy(
                            fullName = fullName,
                            phoneNumber = phoneNumber,
                            emailAddress = emailAddress,
                            company = company,
                            notes = notes,
                            photoUrl = photoUrl,
                            category = category
                        )
                    )
                }
            } else {
                repository.insertContact(
                    Contact(
                        fullName = fullName,
                        phoneNumber = phoneNumber,
                        emailAddress = emailAddress,
                        company = company,
                        notes = notes,
                        photoUrl = photoUrl,
                        category = category
                    )
                )
            }
            _currentScreen.value = Screen.ContactsList
        }
    }

    fun deleteContact(contactId: Long) {
        viewModelScope.launch {
            repository.deleteContactById(contactId)
            _currentScreen.value = Screen.ContactsList
        }
    }
}
