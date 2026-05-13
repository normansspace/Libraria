package com.libraria.app.data.repository

import android.content.Context
import android.net.Uri
import com.libraria.app.data.db.BookDao
import com.libraria.app.data.db.BookEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import com.google.firebase.database.FirebaseDatabase
import java.io.File
import java.io.FileOutputStream

class BookRepository(
    private val bookDao: BookDao,
    private val context: Context
) {

    private val firebaseDatabase = FirebaseDatabase.getInstance().getReference("books")

    private fun encodeEmail(email: String): String {
        return email.replace(".", ",").replace("@", "-")
    }

    fun getAllBooks(): Flow<List<BookEntity>> = bookDao.getAllBooks()

    fun getMyBooks(email: String): Flow<List<BookEntity>> = bookDao.getBooksByUploader(email)

    fun searchBooks(query: String): Flow<List<BookEntity>> = bookDao.searchBooks(query)

    suspend fun getBookById(id: Long): BookEntity? = bookDao.getBookById(id)

    suspend fun countByUploader(email: String): Int = bookDao.countByUploader(email)

    suspend fun countAll(): Int = bookDao.countAll()

    /**
     * Copies the selected URI into internal storage and inserts a BookEntity.
     * Returns the inserted entity ID on success.
     */
    suspend fun uploadBook(
        uri: Uri,
        title: String,
        author: String,
        uploaderEmail: String,
        uploaderName: String
    ): Long = withContext(Dispatchers.IO) {
        val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
        val extension = mimeTypeToExtension(mimeType)
        val fileName = "${System.currentTimeMillis()}.$extension"

        val booksDir = File(context.filesDir, "books").also { it.mkdirs() }
        val destFile = File(booksDir, fileName)

        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output)
            }
        } ?: throw IllegalStateException("Cannot open input stream for URI")

        val entity = BookEntity(
            title = title.trim(),
            author = author.trim(),
            uploaderEmail = uploaderEmail,
            uploaderName = uploaderName,
            fileName = getOriginalFileName(uri) ?: fileName,
            filePath = destFile.absolutePath,
            fileType = mimeType,
            fileSizeBytes = destFile.length()
        )
        val id = bookDao.insertBook(entity)

        // Save metadata to Firebase (Remote Database)
        val remoteBook = mapOf(
            "id" to id,
            "title" to entity.title,
            "author" to entity.author,
            "uploaderEmail" to entity.uploaderEmail,
            "uploaderName" to entity.uploaderName,
            "fileName" to entity.fileName,
            "fileType" to entity.fileType,
            "fileSizeBytes" to entity.fileSizeBytes,
            "uploadedAt" to entity.uploadedAt
        )
        firebaseDatabase.push().setValue(remoteBook)

        id
    }

    suspend fun deleteBook(book: BookEntity) {
        File(book.filePath).delete()
        bookDao.deleteBook(book)
    }

    suspend fun updateBook(book: BookEntity) {
        bookDao.updateBook(book)
        
        // Push update to Firebase (metadata only, will create a new entry since we don't have the key)
        // Ideally we should store the firebase key in BookEntity
        val remoteUpdate = mapOf(
            "id" to book.id,
            "title" to book.title,
            "author" to book.author,
            "status" to "updated",
            "updatedAt" to System.currentTimeMillis()
        )
        firebaseDatabase.push().setValue(remoteUpdate)
    }

    private fun getOriginalFileName(uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                cursor.moveToFirst()
                if (nameIndex >= 0) cursor.getString(nameIndex) else null
            }
        } catch (e: Exception) { null }
    }

    private fun mimeTypeToExtension(mimeType: String): String = when (mimeType) {
        "application/pdf"  -> "pdf"
        "application/epub+zip" -> "epub"
        "text/plain"       -> "txt"
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> "docx"
        else -> "bin"
    }
}
