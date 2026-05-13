package com.libraria.app.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    @Query("SELECT * FROM books ORDER BY uploadedAt DESC")
    fun getAllBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE uploaderEmail = :email ORDER BY uploadedAt DESC")
    fun getBooksByUploader(email: String): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun getBookById(id: Long): BookEntity?

    @Query("SELECT * FROM books WHERE LOWER(title) LIKE '%' || LOWER(:query) || '%' OR LOWER(author) LIKE '%' || LOWER(:query) || '%' ORDER BY uploadedAt DESC")
    fun searchBooks(query: String): Flow<List<BookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookEntity): Long

    @Update
    suspend fun updateBook(book: BookEntity)

    @Delete
    suspend fun deleteBook(book: BookEntity)

    @Query("SELECT COUNT(*) FROM books WHERE uploaderEmail = :email")
    suspend fun countByUploader(email: String): Int

    @Query("SELECT COUNT(*) FROM books")
    suspend fun countAll(): Int
}
