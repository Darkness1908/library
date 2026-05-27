package com.example.library.data.local

import androidx.room.*
import com.example.library.data.model.Book
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    // Получаем список книг живым потоком Flow
    @Query("SELECT * FROM books ORDER BY title ASC")
    fun getAllBooksFlow(): Flow<List<Book>>

    // Добавить или обновить книгу (если id совпадет, она перезапишется)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book)

    // Удалить книгу из таблицы
    @Delete
    suspend fun deleteBook(book: Book)

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun getBookById(id: String): Book?
}
