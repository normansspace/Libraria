package com.libraria.app.upload

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.libraria.app.LibrariaApp
import com.libraria.app.databinding.ActivityUploadBinding
import kotlinx.coroutines.launch

class UploadActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUploadBinding
    private var selectedUri: Uri? = null

    private val app get() = application as LibrariaApp

    private val viewModel: UploadViewModel by viewModels {
        UploadViewModelFactory(app.bookRepository, app.sessionManager)
    }

    private val filePicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { onFileSelected(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUploadBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        binding.layoutFilePicker.setOnClickListener { filePicker.launch("*/*") }
        binding.btnUpload.setOnClickListener { attemptUpload() }

        observeViewModel()
    }

    private fun onFileSelected(uri: Uri) {
        selectedUri = uri

        val fileName = getFileName(uri) ?: "Unknown file"
        val fileSize = getFileSize(uri)

        binding.tvFileName.text = fileName
        binding.tvFileSize.text = formatSize(fileSize)
        binding.layoutFileInfo.visibility = View.VISIBLE
        binding.tvPickerHint.text = "Tap to change file"

        // Auto-fill title if empty
        if (binding.etTitle.text.isNullOrBlank()) {
            val nameWithoutExt = fileName.substringBeforeLast('.').replace(Regex("[-_]"), " ")
            binding.etTitle.setText(nameWithoutExt)
        }
    }

    private fun attemptUpload() {
        val uri   = selectedUri
        val title  = binding.etTitle.text.toString().trim()
        val author = binding.etAuthor.text.toString().trim()

        if (uri == null) {
            Toast.makeText(this, "Please select a file first", Toast.LENGTH_SHORT).show()
            return
        }
        if (title.isBlank()) {
            binding.etTitle.error = "Title is required"
            return
        }
        viewModel.upload(uri, title, author)
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                when (state) {
                    is UploadUiState.Idle    -> setLoading(false)
                    is UploadUiState.Loading -> setLoading(true, state.progress)
                    is UploadUiState.Success -> {
                        Toast.makeText(this@UploadActivity, "Book added to library!", Toast.LENGTH_SHORT).show()
                        setResult(Activity.RESULT_OK)
                        finish()
                    }
                    is UploadUiState.Error -> {
                        setLoading(false)
                        Toast.makeText(this@UploadActivity, state.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun setLoading(loading: Boolean, message: String = "Uploading…") {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.tvProgress.visibility  = if (loading) View.VISIBLE else View.GONE
        binding.tvProgress.text = message
        binding.btnUpload.isEnabled = !loading
        binding.layoutFilePicker.isEnabled = !loading
    }

    private fun getFileName(uri: Uri): String? {
        return contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            cursor.moveToFirst()
            if (idx >= 0) cursor.getString(idx) else null
        }
    }

    private fun getFileSize(uri: Uri): Long {
        return contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
            cursor.moveToFirst()
            if (idx >= 0) cursor.getLong(idx) else 0L
        } ?: 0L
    }

    private fun formatSize(bytes: Long): String {
        return when {
            bytes >= 1_000_000 -> "%.1f MB".format(bytes / 1_000_000f)
            bytes >= 1_000     -> "${bytes / 1_000} KB"
            else               -> "$bytes B"
        }
    }
}
