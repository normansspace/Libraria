package com.libraria.app

import android.app.Application
import com.libraria.app.data.SessionManager
import com.libraria.app.data.db.AppDatabase
import com.libraria.app.data.repository.BookRepository
import com.libraria.app.data.repository.ChatRepository
import com.libraria.app.data.repository.UserRepository

class LibrariaApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val userRepository by lazy { UserRepository(database.userDao(), this) }
    val bookRepository by lazy { BookRepository(database.bookDao(), this) }
    val sessionManager by lazy { SessionManager(this) }
    val chatRepository by lazy { ChatRepository() }
}
