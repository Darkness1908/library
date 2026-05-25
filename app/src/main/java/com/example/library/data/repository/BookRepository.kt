package com.example.library.data.repository

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import com.example.library.data.model.Book
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import androidx.core.content.edit

class BookRepository(context: Context) {

    private val prefs = context.getSharedPreferences("library_prefs", Context.MODE_PRIVATE)

    private val _books = mutableStateListOf<Book>()

    init {
        loadBooks()
    }

    fun getBooks() = _books

    private fun saveBooks() {
        val json = Json.encodeToString(_books.toList())
        prefs.edit { putString("books_list", json) }
    }

    private fun loadBooks() {
        val json = prefs.getString("books_list", null)
        if (json != null) {
            try {
                val savedBooks = Json.decodeFromString<List<Book>>(json)
                _books.clear()
                _books.addAll(savedBooks)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun add(book: Book) {
        _books.add(book)
        saveBooks()
    }

    fun delete(book: Book): Boolean {
        val removed = _books.remove(book)
        if (removed) saveBooks()
        return removed
    }

    fun update(updated: Book, index: Int) {
        if (index in _books.indices) {
            _books[index] = updated
            saveBooks()
        }
    }

    fun findIndex(book: Book): Int {
        return _books.indexOfFirst { it.id == book.id }
    }

    fun findById(id: String): Book? {
        return _books.find { it.id == id }
    }
}



//import androidx.compose.runtime.mutableStateListOf
//import com.example.library.data.model.Book

//class BookRepository {
//
//    private val books = mutableStateListOf<Book>()
//    fun getBooks() = books
//    fun add(book: Book) = books.add(book)
//    fun delete(book: Book) = books.remove(book)
//    fun update(updated: Book, index: Int) {
//        books[index] = updated
//    }
//    fun updateStatus() {
//
//    }
//    fun updateRating(rating: Int, index: Int, book: Book) {
//        books[index] = book.copy(rating = rating)
//    }
//    fun findIndex(book: Book) : Int {
//        return books.indexOfFirst { it.id == book.id }
//    }
//
//    fun findById(id: String): Book? {
//        return books.find { it.id == id }
//    }
//}