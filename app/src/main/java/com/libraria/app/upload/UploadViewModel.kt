package com.libraria.app.upload

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.libraria.app.data.SessionManager
import com.libraria.app.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UploadUiState {
    object Idle : UploadUiState()
    data class Loading(val progress: String = "Copying file…") : UploadUiState()
    object Success : UploadUiState()
    data class Error(val message: String) : UploadUiState()
}

class UploadViewModel(
    private val bookRepository: BookRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UploadUiState>(UploadUiState.Idle)
    val uiState: StateFlow<UploadUiState> = _uiState

    fun upload(uri: Uri, title: String, author: String) {
        val email = sessionManager.getEmail() ?: run {
            _uiState.value = UploadUiState.Error("You must be signed in to upload")
            return
        }
        val name = sessionManager.getName() ?: email

        viewModelScope.launch {
            _uiState.value = UploadUiState.Loading("Copying file…")
            try {
                _uiState.value = UploadUiState.Loading("Saving to library…")
                bookRepository.uploadBook(uri, title, author, email, name)
                _uiState.value = UploadUiState.Success
            } catch (e: Exception) {
                _uiState.value = UploadUiState.Error("Upload failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }
}

class UploadViewModelFactory(
    private val bookRepository: BookRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return UploadViewModel(bookRepository, sessionManager) as T
    }
}
