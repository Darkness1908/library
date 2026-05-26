package com.example.library.data.repository

import com.example.library.data.local.BookDao
import com.example.library.data.model.Book
import kotlinx.coroutines.flow.Flow

// Принимаем готовый Dao вместо Context
class BookRepository(private val bookDao: BookDao) {

    // Возвращаем "живой" поток данных Flow прямо из Room
    fun getBooks(): Flow<List<Book>> = bookDao.getAllBooksFlow()

    // Добавление новой книги
    suspend fun add(book: Book) {
        bookDao.insertBook(book)
    }

    // Удаление книги по объекту
    suspend fun delete(book: Book) {
        bookDao.deleteBook(book)
    }

    // Обновление книги (в Room стратегия REPLACE перезапишет данные по совпавшему id)
    suspend fun update(book: Book) {
        bookDao.insertBook(book)
    }

    // Честный поиск книги в базе данных по её уникальному ID
    suspend fun findById(id: String): Book? {
        return bookDao.getBookById(id)
    }
}




