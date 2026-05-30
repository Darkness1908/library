package com.example.library.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.library.data.model.Book
import com.example.library.data.repository.BookRepository
import com.example.library.data.repository.Statistics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
enum class SortType(val label: String) {
    AUTHOR("Автор"),
    YEAR("Год"),
    RATING("Рейтинг"),
    STATUS("Статус чтения"),
    UPDATED_AT("Время последнего обновления")
}
enum class SortDirection {
    ASC,
    DESC
}
@HiltViewModel
class BookViewModel @Inject constructor(
    private val repository: BookRepository
) : ViewModel() {
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _sortType = MutableStateFlow(SortType.AUTHOR)
    val sortType = _sortType
    private val _sortDirection = MutableStateFlow(SortDirection.ASC)
    val sortDirection = _sortDirection

    fun setSortType(type: SortType) {
        _sortType.value = type
    }

    fun setSortDirection(dir: SortDirection) {
        _sortDirection.value = dir
    }


    val books: StateFlow<List<Book>> = combine(
        repository.getBooks(),
        sortType,
        sortDirection
    ) { books, type, direction ->
        val sorted = when (type) {

            SortType.AUTHOR ->
                books.sortedBy { it.title }

            SortType.YEAR ->
                books.sortedBy { it.year.toIntOrNull() ?: 0 }

            SortType.RATING ->
                books.sortedBy { it.rating }

            SortType.STATUS ->
                books.sortedBy { it.status.ordinal }

            SortType.UPDATED_AT ->
                books.sortedBy { it.updatedAt }
        }

        if (direction == SortDirection.DESC) {
            sorted.reversed()
        } else {
            sorted
        }
    }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val statistics: StateFlow<Statistics?> =
        repository.getStatistics()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
    fun refreshBooks() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                repository.refreshBooks()
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun addBook(book: Book) {
        viewModelScope.launch {
            repository.add(book)
        }
    }
    fun deleteBook(book: Book) {
        viewModelScope.launch {
            repository.delete(book)
        }
    }
    fun editBook(book: Book) {
        viewModelScope.launch {
            repository.update(book)
        }
    }
    fun findBookById(id: String): Book? {
        return books.value.find { it.id == id }
    }
    fun clearError() {
        _error.value = null
    }
}