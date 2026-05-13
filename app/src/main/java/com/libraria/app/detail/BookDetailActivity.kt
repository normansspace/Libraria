package com.libraria.app.detail

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.libraria.app.LibrariaApp
import com.libraria.app.R
import com.libraria.app.data.db.BookEntity
import com.libraria.app.databinding.ActivityBookDetailBinding
import com.libraria.app.library.BookCoverView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class BookDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_BOOK_ID = "extra_book_id"
    }

    private lateinit var binding: ActivityBookDetailBinding
    private val app get() = application as LibrariaApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        val bookId = intent.getLongExtra(EXTRA_BOOK_ID, -1L)
        if (bookId == -1L) { finish(); return }

        loadBook(bookId)
    }

    private fun loadBook(bookId: Long) {
        lifecycleScope.launch {
            val book = app.bookRepository.getBookById(bookId)
            if (book == null) { finish(); return@launch }

            // Populate UI
            binding.bookCoverView.setBook(book.title, book.author)
            binding.tvTitle.text  = book.title
            binding.tvAuthor.text = if (book.author.isBlank()) "Unknown author" else "by ${book.author}"
            binding.tvUploader.text = "Uploaded by ${book.uploaderName}"
            binding.tvFormat.text   = book.fileName.substringAfterLast('.', "?").uppercase()
            binding.tvSize.text     = formatSize(book.fileSizeBytes)
            binding.tvDate.text     = java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.getDefault())
                .format(java.util.Date(book.uploadedAt))

            val file = File(book.filePath)
            if (!file.exists()) {
                binding.btnOpen.visibility = View.GONE
                binding.btnDownload.visibility = View.GONE
                binding.tvFileError.visibility = View.VISIBLE
                return@launch
            }

            // PDF first-page thumbnail
            if (book.fileType == "application/pdf") {
                renderPdfThumbnail(file)
            }

            val isPdf = book.fileType == "application/pdf"
            val isTxt = book.fileType == "text/plain" || book.fileName.endsWith(".txt")

            binding.btnOpen.text = when {
                isPdf -> "Read PDF"
                isTxt -> "Read text"
                else  -> "Open file"
            }

            binding.btnOpen.setOnClickListener {
                if (isTxt) openTextReader(file, book.title)
                else openWithSystem(file, book.fileType)
            }

            binding.btnDownload.setOnClickListener {
                downloadBook(book)
            }

            // Show owner actions if it's the user's book
            if (book.uploaderEmail == app.sessionManager.getEmail()) {
                binding.ownerActions.visibility = View.VISIBLE
                binding.btnDelete.setOnClickListener { showDeleteConfirmation(book) }
                binding.btnEdit.setOnClickListener { showEditDialog(book) }
            }
        }
    }

    private fun showDeleteConfirmation(book: BookEntity) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete book?")
            .setMessage("Are you sure you want to permanently delete '${book.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    app.bookRepository.deleteBook(book)
                    Toast.makeText(this@BookDetailActivity, "Book deleted", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditDialog(book: BookEntity) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_book, null)
        val etTitle = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etTitle)
        val etAuthor = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etAuthor)
        
        etTitle.setText(book.title)
        etAuthor.setText(book.author)

        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Edit book details")
            .setView(dialogView)
            .setPositiveButton("Save", null) // Set to null to handle manually for validation
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val newTitle = etTitle.text.toString().trim()
                val newAuthor = etAuthor.text.toString().trim()
                if (newTitle.isNotEmpty()) {
                    lifecycleScope.launch {
                        val updatedBook = book.copy(title = newTitle, author = newAuthor)
                        app.bookRepository.updateBook(updatedBook)
                        loadBook(book.id) // Refresh UI
                        Toast.makeText(this@BookDetailActivity, "Updated successfully", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                } else {
                    etTitle.error = "Title cannot be empty"
                }
            }
        }
        dialog.show()
    }

    private fun downloadBook(book: BookEntity) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val sourceFile = File(book.filePath)
                val resolver = contentResolver
                
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, book.fileName)
                        put(MediaStore.MediaColumns.MIME_TYPE, book.fileType)
                        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    }

                    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: throw Exception("Failed to create MediaStore entry")

                    resolver.openOutputStream(uri)?.use { output ->
                        FileInputStream(sourceFile).use { input ->
                            input.copyTo(output)
                        }
                    } ?: throw Exception("Failed to open output stream")
                } else {
                    // Pre-Q (API 26-28)
                    val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    val destFile = File(downloadsDir, book.fileName)
                    
                    FileInputStream(sourceFile).use { input ->
                        FileOutputStream(destFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@BookDetailActivity, "Downloaded to Downloads folder", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@BookDetailActivity, "Download failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private suspend fun renderPdfThumbnail(file: File) = withContext(Dispatchers.IO) {
        try {
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            val page = renderer.openPage(0)
            val scale = 400f / page.width
            val bmp = Bitmap.createBitmap(
                (page.width * scale).toInt(),
                (page.height * scale).toInt(),
                Bitmap.Config.ARGB_8888
            )
            bmp.eraseColor(android.graphics.Color.WHITE)
            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close(); renderer.close(); pfd.close()
            withContext(Dispatchers.Main) {
                binding.bookCoverView.visibility = View.GONE
                binding.pdfThumbnail.apply {
                    visibility = View.VISIBLE
                    setImageBitmap(bmp)
                }
            }
        } catch (_: Exception) { /* fall back to drawn cover */ }
    }

    private fun openTextReader(file: File, title: String) {
        val intent = Intent(this, TextReaderActivity::class.java)
        intent.putExtra(TextReaderActivity.EXTRA_FILE_PATH, file.absolutePath)
        intent.putExtra(TextReaderActivity.EXTRA_TITLE, title)
        startActivity(intent)
    }

    private fun openWithSystem(file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "No app found to open this file type", Toast.LENGTH_SHORT).show()
        }
    }

    private fun formatSize(bytes: Long): String = when {
        bytes >= 1_000_000 -> "%.1f MB".format(bytes / 1_000_000f)
        bytes >= 1_000     -> "${bytes / 1_000} KB"
        else               -> "$bytes B"
    }
}
