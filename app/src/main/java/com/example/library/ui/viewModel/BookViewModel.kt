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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookViewModel @Inject constructor(
    private val repository: BookRepository
) : ViewModel() {
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    val books: StateFlow<List<Book>> = repository.getBooks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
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

    val statistics: StateFlow<Statistics?> =
        repository.getStatistics()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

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