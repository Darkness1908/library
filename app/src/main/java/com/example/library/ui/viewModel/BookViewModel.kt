package com.example.library.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.library.data.model.Book
import com.example.library.data.repository.BookRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BookViewModel(private val repository: BookRepository) : ViewModel() {

    // 2. Превращаем поток Flow из репозитория в StateFlow, чтобы Jetpack Compose умел его читать
    val books: StateFlow<List<Book>> = repository.getBooks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 3. Все операции записи запускаем внутри корутины viewModelScope.launch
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

    // 4. Передаем только объект книги, без всяких ID и индексов
    fun editBook(book: Book) {
        viewModelScope.launch {
            repository.update(book)
        }
    }

    // 5. Ищем книгу по ID прямо в памяти из уже загруженного списка книг
    fun findBookById(id: String): Book? {
        return books.value.find { it.id == id }
    }
}


