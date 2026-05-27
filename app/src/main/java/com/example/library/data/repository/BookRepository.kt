package com.example.library.data.repository

import com.example.library.data.local.BookDao
import com.example.library.data.model.Book
import com.example.library.data.network.BookApi
import com.example.library.ui.screen.BookStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepository @Inject constructor(
    private val bookDao: BookDao,
    private val api: BookApi,
) {

    fun getBooks(): Flow<List<Book>> =
        bookDao.getAllBooksFlow()

    suspend fun add(book: Book) {
        bookDao.insertBook(book)
    }

    suspend fun delete(book: Book) {
        bookDao.deleteBook(book)
    }

    suspend fun update(book: Book) {
        bookDao.insertBook(book)
    }

    suspend fun findById(id: String): Book? {
        return bookDao.getBookById(id)
    }

    suspend fun refreshBooks() {

        val response = api.getBooks()

        if (!response.isSuccessful) {
            throw Exception("HTTP error: ${response.code()}")
        }

        val body = response.body()
            ?: throw Exception("Empty response body")

        body.books.forEach { dto ->

            val local = bookDao.getBookById(dto.id)

            val merged = Book(
                id = dto.id,
                title = dto.title,
                author = dto.author,
                year = dto.year.toString(),
                description = dto.description,

                rating = local?.rating ?: 0,
                status = local?.status ?: BookStatus.NOT_STARTED,
                myNote = local?.myNote ?: "",
                startDate = local?.startDate,
                endDate = local?.endDate,
                shortDescription = local?.shortDescription ?: ""
            )

            bookDao.insertBook(merged)
        }
    }
}