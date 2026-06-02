package com.example.library.data.repository

import com.example.library.data.local.BookDao
import com.example.library.data.model.Book
import com.example.library.data.network.BookApi
import com.example.library.ui.screen.BookStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton
// ДОДЕЛАТЬ ТУТ!!!

data class Statistics(
    val finishedBooksAmount: Int,
    val averageReadingTimeDays: Int?,
    val averageRating: Double?
)
@Singleton
class BookRepository @Inject constructor(
    private val bookDao: BookDao,
    private val api: BookApi,
) {

    fun getBooks(): Flow<List<Book>> =
        bookDao.getAllBooksFlow()

    fun getStatistics(): Flow<Statistics> {
        return combine(
            bookDao.getFinishedBooksCount(),
            bookDao.getAverageReadingTimeDays(),
            bookDao.getAverageRating()
        ) { finishedCount, avgReadingTime, avgRating ->
            Statistics(
                finishedBooksAmount = finishedCount,
                averageReadingTimeDays = avgReadingTime,
                averageRating = avgRating
            )
        }
    }

    suspend fun add(book: Book) {
        bookDao.insertBook(book)
    }

    suspend fun delete(book: Book) {
        bookDao.deleteBook(book)
    }

    suspend fun update(book: Book) {
        bookDao.insertBook(book)
    }

    suspend fun refreshBooks() {
        val response = api.getBooks()
        if (!response.isSuccessful) {
            throw Exception("HTTP-ошибка: ${response.code()}")
        }
        val body = response.body()
            ?: throw Exception("Пустое тело запроса")

        body.books.forEach { dto ->
            var refreshedBook: Book;
            refreshedBook = Book(
                id = dto.id,
                title = dto.title,
                author = dto.author,
                year = dto.year.toString(),
                shortDescription = dto.shortDescription
            )
            val local = bookDao.getBookById(dto.id)
            if (local == null) {
                refreshedBook = refreshedBook.copy(
                    rating = dto.rating ?: 0,
                    status = if (dto.readStatus != null)
                        BookStatus.valueOf(dto.readStatus)
                    else BookStatus.NOT_STARTED,
                    myNote = "",
                    startDate = LocalDate.parse(dto.startDate),
                    endDate = LocalDate.parse(dto.endDate),
                    description = "",
                    updatedAt = LocalDateTime.parse(dto.updatedAt)
                )

            }
            else if (local.updatedAt.isBefore(LocalDateTime.parse(dto.updatedAt))) {
                refreshedBook = refreshedBook.copy(
                    rating = local.rating,
                    status = local.status,
                    myNote = local.myNote,
                    startDate = local.startDate,
                    endDate = local.endDate,
                    description = local.description,
                    updatedAt = local.updatedAt
                )
            }
            else refreshedBook = local
            bookDao.insertBook(refreshedBook)
        }
    }
    //    suspend fun getBookById(id: String): Book? {
//        return bookDao.getBookById(id)
//    }
}

