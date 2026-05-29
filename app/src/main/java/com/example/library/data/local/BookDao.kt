package com.example.library.data.local

import androidx.room.*
import com.example.library.data.model.Book
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    @Query("SELECT * FROM books ORDER BY updatedAt DESC")
    fun getAllBooksFlow(): Flow<List<Book>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book)

    @Delete
    suspend fun deleteBook(book: Book)

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun getBookById(id: String): Book?

    @Query("""
    SELECT COUNT(*) FROM books 
    WHERE status = 'FINISHED'
    """)
    fun getFinishedBooksCount(): Flow<Int>

    @Query("""
    SELECT AVG(julianday(endDate) - julianday(startDate)) FROM books
    WHERE startDate IS NOT NULL
      AND endDate IS NOT NULL
    """)
    fun getAverageReadingTimeDays(): Flow<Int?>

    @Query("""
    SELECT AVG(rating) FROM books
    WHERE rating > 0
    """)
    fun getAverageRating(): Flow<Double?>
}
