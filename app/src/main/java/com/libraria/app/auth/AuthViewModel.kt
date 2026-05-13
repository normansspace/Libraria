package com.libraria.app.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.libraria.app.data.SessionManager
import com.libraria.app.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle    : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Email and password are required")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val user = userRepository.loginUser(email, password)
            if (user != null) {
                sessionManager.saveSession(user.email, user.name)
                _uiState.value = AuthUiState.Success
            } else {
                _uiState.value = AuthUiState.Error("Incorrect email or password")
            }
        }
    }

    fun signUp(name: String, email: String, password: String) {
        when {
            name.isBlank()          -> { _uiState.value = AuthUiState.Error("Name is required"); return }
            email.isBlank()         -> { _uiState.value = AuthUiState.Error("Email is required"); return }
            !email.contains("@")    -> { _uiState.value = AuthUiState.Error("Enter a valid email address"); return }
            password.length < 6     -> { _uiState.value = AuthUiState.Error("Password must be at least 6 characters"); return }
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val user = userRepository.registerUser(name, email, password)
            if (user != null) {
                sessionManager.saveSession(user.email, user.name)
                _uiState.value = AuthUiState.Success
            } else {
                _uiState.value = AuthUiState.Error("An account with this email already exists")
            }
        }
    }

    fun resetPassword(email: String, newPassword: String) {
        if (email.isBlank() || newPassword.length < 6) {
            _uiState.value = AuthUiState.Error("Valid email and password (min 6 chars) required")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val success = userRepository.resetPassword(email, newPassword)
            if (success) {
                _uiState.value = AuthUiState.Success
            } else {
                _uiState.value = AuthUiState.Error("Email not found")
            }
        }
    }
}

class AuthViewModelFactory(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return AuthViewModel(userRepository, sessionManager) as T
    }
}
