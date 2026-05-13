package com.libraria.app.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.libraria.app.data.SessionManager
import com.libraria.app.data.model.ChatMessage
import com.libraria.app.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val chatRepository: ChatRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    init {
        viewModelScope.launch {
            chatRepository.getMessages().collect {
                _messages.value = it
            }
        }
    }

    fun sendMessage(message: String) {
        if (message.isBlank()) return
        val name = sessionManager.getName() ?: "Anonymous"
        val email = sessionManager.getEmail() ?: ""
        chatRepository.sendMessage(name, email, message)
    }

    fun getCurrentUserEmail(): String = sessionManager.getEmail() ?: ""
}

class ChatViewModelFactory(
    private val chatRepository: ChatRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return ChatViewModel(chatRepository, sessionManager) as T
    }
}
