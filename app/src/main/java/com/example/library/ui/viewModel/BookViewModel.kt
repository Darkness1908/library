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
enum class FilterType(val label: String) {
    NONE("Без фильтрации"),
    AUTHOR("По автору"),
    YEAR("По году"),
    STATUS("По статусу чтения"),
    RATING("По рейтингу"),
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
    val sortType = _sortType.asStateFlow()
    private val _sortDirection = MutableStateFlow(SortDirection.ASC)
    val sortDirection = _sortDirection.asStateFlow()
    private val _filterType = MutableStateFlow(FilterType.NONE)
    val filterType = _filterType.asStateFlow()
    private val _filterValue = MutableStateFlow<String?>(null)
    val filterValue = _filterValue.asStateFlow()
    fun clearError() {
        _error.value = null
    }
    fun setSortType(type: SortType) {
        _sortType.value = type
    }
    fun setSortDirection(dir: SortDirection) {
        _sortDirection.value = dir
    }
    fun setFilterType(type: FilterType) {
        _filterType.value = type
        if (type == FilterType.NONE)
            _filterValue.value = null
    }
    fun setFilterValue(value: String?) {
        _filterValue.value = value
    }
    val books: StateFlow<List<Book>> = combine(
        repository.getBooks(),
        filterType,
        sortType,
        sortDirection,
        filterValue
    ) { books, filterType, sortType, sortDirection, filterValue ->

        val filtered = when {
            filterType == FilterType.NONE || filterValue == null -> books

            filterType == FilterType.AUTHOR ->
                books.filter { it.author == filterValue }

            filterType == FilterType.YEAR ->
                books.filter { it.year.toIntOrNull() == filterValue.toIntOrNull() }

            filterType == FilterType.STATUS ->
                books.filter { it.status.name == filterValue }

            filterType == FilterType.RATING ->
                books.filter { it.rating == filterValue.toIntOrNull() }

            else -> books
        }

        val sorted = when (sortType) {
            SortType.AUTHOR ->
                filtered.sortedBy { it.author }

            SortType.YEAR ->
                filtered.sortedBy { it.year.toIntOrNull() ?: 0 }

            SortType.RATING ->
                filtered.sortedBy { it.rating }

            SortType.STATUS ->
                filtered.sortedBy { it.status.ordinal }

            SortType.UPDATED_AT ->
                filtered.sortedBy { it.updatedAt }
        }

        if (sortDirection == SortDirection.DESC) {
            sorted.reversed()
        } else {
            sorted
        }
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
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
}