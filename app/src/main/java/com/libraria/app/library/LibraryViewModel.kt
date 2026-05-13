package com.libraria.app.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.libraria.app.data.SessionManager
import com.libraria.app.data.db.BookEntity
import com.libraria.app.data.repository.BookRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class LibraryFilter { ALL, MINE }

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModel(
    private val bookRepository: BookRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _filter      = MutableStateFlow(LibraryFilter.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _refreshTick = MutableStateFlow(0)

    val activeFilter: StateFlow<LibraryFilter> = _filter

    val books: StateFlow<List<BookEntity>> = combine(
        _filter, _searchQuery, _refreshTick
    ) { filter, query, _ -> Pair(filter, query) }
        .flatMapLatest { (filter, query) ->
            val email = sessionManager.getEmail() ?: ""
            when {
                query.isNotBlank() -> bookRepository.searchBooks(query)
                filter == LibraryFilter.MINE -> bookRepository.getMyBooks(email)
                else -> bookRepository.getAllBooks()
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setFilter(filter: LibraryFilter) { _filter.value = filter }

    fun setSearchQuery(query: String) { _searchQuery.value = query }

    fun refresh() { _refreshTick.value++ }
}

class LibraryViewModelFactory(
    private val bookRepository: BookRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return LibraryViewModel(bookRepository, sessionManager) as T
    }
}
