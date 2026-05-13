package com.libraria.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String = "",
    val uploaderEmail: String,
    val uploaderName: String,
    val fileName: String,
    val filePath: String,       // absolute path in internal storage
    val fileType: String,       // MIME type
    val fileSizeBytes: Long,
    val uploadedAt: Long = System.currentTimeMillis()
)
