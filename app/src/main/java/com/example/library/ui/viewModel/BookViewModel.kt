package com.example.library.ui.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import com.example.library.data.model.Book
import com.example.library.data.repository.BookRepository

class BookViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BookRepository = BookRepository(application)
    val books = repository.getBooks()
    fun addBook(book: Book) = repository.add(book)
    fun deleteBook(book: Book) = repository.delete(book)

    fun editBook(book: Book) {
        val index = repository.findIndex(book)
        repository.update(book, index)
    }
    fun findBookById(id: String) = repository.findById(id)
}

//import androidx.lifecycle.ViewModel
//import com.example.library.data.model.Book
//import com.example.library.data.repository.BookRepository
//
//class BookViewModel(
//    private val repository: BookRepository = BookRepository()
//) : ViewModel() {
//
//    val books = repository.getBooks()
//    fun addBook(book: Book) = repository.add(book)
//    fun deleteBook(book: Book) = repository.delete(book)
//
//    fun editBook(book: Book) {
//        val index = repository.findIndex(book)
//        repository.update(book, index)
//    }
//
//    fun updateRating(book: Book, rating: Int) {
//        val index = repository.findIndex(book)
//        repository.updateRating(rating, index, book)
//    }
//
//    fun findBookById(id: String) = repository.findById(id)
//}