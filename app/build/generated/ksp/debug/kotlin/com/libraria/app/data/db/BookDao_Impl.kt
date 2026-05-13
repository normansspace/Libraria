package com.libraria.app.`data`.db

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class BookDao_Impl(
  __db: RoomDatabase,
) : BookDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfBookEntity: EntityInsertAdapter<BookEntity>

  private val __deleteAdapterOfBookEntity: EntityDeleteOrUpdateAdapter<BookEntity>

  private val __updateAdapterOfBookEntity: EntityDeleteOrUpdateAdapter<BookEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfBookEntity = object : EntityInsertAdapter<BookEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `books` (`id`,`title`,`author`,`uploaderEmail`,`uploaderName`,`fileName`,`filePath`,`fileType`,`fileSizeBytes`,`uploadedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: BookEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.author)
        statement.bindText(4, entity.uploaderEmail)
        statement.bindText(5, entity.uploaderName)
        statement.bindText(6, entity.fileName)
        statement.bindText(7, entity.filePath)
        statement.bindText(8, entity.fileType)
        statement.bindLong(9, entity.fileSizeBytes)
        statement.bindLong(10, entity.uploadedAt)
      }
    }
    this.__deleteAdapterOfBookEntity = object : EntityDeleteOrUpdateAdapter<BookEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `books` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: BookEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfBookEntity = object : EntityDeleteOrUpdateAdapter<BookEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `books` SET `id` = ?,`title` = ?,`author` = ?,`uploaderEmail` = ?,`uploaderName` = ?,`fileName` = ?,`filePath` = ?,`fileType` = ?,`fileSizeBytes` = ?,`uploadedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: BookEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.author)
        statement.bindText(4, entity.uploaderEmail)
        statement.bindText(5, entity.uploaderName)
        statement.bindText(6, entity.fileName)
        statement.bindText(7, entity.filePath)
        statement.bindText(8, entity.fileType)
        statement.bindLong(9, entity.fileSizeBytes)
        statement.bindLong(10, entity.uploadedAt)
        statement.bindLong(11, entity.id)
      }
    }
  }

  public override suspend fun insertBook(book: BookEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfBookEntity.insertAndReturnId(_connection, book)
    _result
  }

  public override suspend fun deleteBook(book: BookEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfBookEntity.handle(_connection, book)
  }

  public override suspend fun updateBook(book: BookEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfBookEntity.handle(_connection, book)
  }

  public override fun getAllBooks(): Flow<List<BookEntity>> {
    val _sql: String = "SELECT * FROM books ORDER BY uploadedAt DESC"
    return createFlow(__db, false, arrayOf("books")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfAuthor: Int = getColumnIndexOrThrow(_stmt, "author")
        val _columnIndexOfUploaderEmail: Int = getColumnIndexOrThrow(_stmt, "uploaderEmail")
        val _columnIndexOfUploaderName: Int = getColumnIndexOrThrow(_stmt, "uploaderName")
        val _columnIndexOfFileName: Int = getColumnIndexOrThrow(_stmt, "fileName")
        val _columnIndexOfFilePath: Int = getColumnIndexOrThrow(_stmt, "filePath")
        val _columnIndexOfFileType: Int = getColumnIndexOrThrow(_stmt, "fileType")
        val _columnIndexOfFileSizeBytes: Int = getColumnIndexOrThrow(_stmt, "fileSizeBytes")
        val _columnIndexOfUploadedAt: Int = getColumnIndexOrThrow(_stmt, "uploadedAt")
        val _result: MutableList<BookEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BookEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpAuthor: String
          _tmpAuthor = _stmt.getText(_columnIndexOfAuthor)
          val _tmpUploaderEmail: String
          _tmpUploaderEmail = _stmt.getText(_columnIndexOfUploaderEmail)
          val _tmpUploaderName: String
          _tmpUploaderName = _stmt.getText(_columnIndexOfUploaderName)
          val _tmpFileName: String
          _tmpFileName = _stmt.getText(_columnIndexOfFileName)
          val _tmpFilePath: String
          _tmpFilePath = _stmt.getText(_columnIndexOfFilePath)
          val _tmpFileType: String
          _tmpFileType = _stmt.getText(_columnIndexOfFileType)
          val _tmpFileSizeBytes: Long
          _tmpFileSizeBytes = _stmt.getLong(_columnIndexOfFileSizeBytes)
          val _tmpUploadedAt: Long
          _tmpUploadedAt = _stmt.getLong(_columnIndexOfUploadedAt)
          _item = BookEntity(_tmpId,_tmpTitle,_tmpAuthor,_tmpUploaderEmail,_tmpUploaderName,_tmpFileName,_tmpFilePath,_tmpFileType,_tmpFileSizeBytes,_tmpUploadedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getBooksByUploader(email: String): Flow<List<BookEntity>> {
    val _sql: String = "SELECT * FROM books WHERE uploaderEmail = ? ORDER BY uploadedAt DESC"
    return createFlow(__db, false, arrayOf("books")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, email)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfAuthor: Int = getColumnIndexOrThrow(_stmt, "author")
        val _columnIndexOfUploaderEmail: Int = getColumnIndexOrThrow(_stmt, "uploaderEmail")
        val _columnIndexOfUploaderName: Int = getColumnIndexOrThrow(_stmt, "uploaderName")
        val _columnIndexOfFileName: Int = getColumnIndexOrThrow(_stmt, "fileName")
        val _columnIndexOfFilePath: Int = getColumnIndexOrThrow(_stmt, "filePath")
        val _columnIndexOfFileType: Int = getColumnIndexOrThrow(_stmt, "fileType")
        val _columnIndexOfFileSizeBytes: Int = getColumnIndexOrThrow(_stmt, "fileSizeBytes")
        val _columnIndexOfUploadedAt: Int = getColumnIndexOrThrow(_stmt, "uploadedAt")
        val _result: MutableList<BookEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BookEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpAuthor: String
          _tmpAuthor = _stmt.getText(_columnIndexOfAuthor)
          val _tmpUploaderEmail: String
          _tmpUploaderEmail = _stmt.getText(_columnIndexOfUploaderEmail)
          val _tmpUploaderName: String
          _tmpUploaderName = _stmt.getText(_columnIndexOfUploaderName)
          val _tmpFileName: String
          _tmpFileName = _stmt.getText(_columnIndexOfFileName)
          val _tmpFilePath: String
          _tmpFilePath = _stmt.getText(_columnIndexOfFilePath)
          val _tmpFileType: String
          _tmpFileType = _stmt.getText(_columnIndexOfFileType)
          val _tmpFileSizeBytes: Long
          _tmpFileSizeBytes = _stmt.getLong(_columnIndexOfFileSizeBytes)
          val _tmpUploadedAt: Long
          _tmpUploadedAt = _stmt.getLong(_columnIndexOfUploadedAt)
          _item = BookEntity(_tmpId,_tmpTitle,_tmpAuthor,_tmpUploaderEmail,_tmpUploaderName,_tmpFileName,_tmpFilePath,_tmpFileType,_tmpFileSizeBytes,_tmpUploadedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getBookById(id: Long): BookEntity? {
    val _sql: String = "SELECT * FROM books WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfAuthor: Int = getColumnIndexOrThrow(_stmt, "author")
        val _columnIndexOfUploaderEmail: Int = getColumnIndexOrThrow(_stmt, "uploaderEmail")
        val _columnIndexOfUploaderName: Int = getColumnIndexOrThrow(_stmt, "uploaderName")
        val _columnIndexOfFileName: Int = getColumnIndexOrThrow(_stmt, "fileName")
        val _columnIndexOfFilePath: Int = getColumnIndexOrThrow(_stmt, "filePath")
        val _columnIndexOfFileType: Int = getColumnIndexOrThrow(_stmt, "fileType")
        val _columnIndexOfFileSizeBytes: Int = getColumnIndexOrThrow(_stmt, "fileSizeBytes")
        val _columnIndexOfUploadedAt: Int = getColumnIndexOrThrow(_stmt, "uploadedAt")
        val _result: BookEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpAuthor: String
          _tmpAuthor = _stmt.getText(_columnIndexOfAuthor)
          val _tmpUploaderEmail: String
          _tmpUploaderEmail = _stmt.getText(_columnIndexOfUploaderEmail)
          val _tmpUploaderName: String
          _tmpUploaderName = _stmt.getText(_columnIndexOfUploaderName)
          val _tmpFileName: String
          _tmpFileName = _stmt.getText(_columnIndexOfFileName)
          val _tmpFilePath: String
          _tmpFilePath = _stmt.getText(_columnIndexOfFilePath)
          val _tmpFileType: String
          _tmpFileType = _stmt.getText(_columnIndexOfFileType)
          val _tmpFileSizeBytes: Long
          _tmpFileSizeBytes = _stmt.getLong(_columnIndexOfFileSizeBytes)
          val _tmpUploadedAt: Long
          _tmpUploadedAt = _stmt.getLong(_columnIndexOfUploadedAt)
          _result = BookEntity(_tmpId,_tmpTitle,_tmpAuthor,_tmpUploaderEmail,_tmpUploaderName,_tmpFileName,_tmpFilePath,_tmpFileType,_tmpFileSizeBytes,_tmpUploadedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun searchBooks(query: String): Flow<List<BookEntity>> {
    val _sql: String = "SELECT * FROM books WHERE LOWER(title) LIKE '%' || LOWER(?) || '%' OR LOWER(author) LIKE '%' || LOWER(?) || '%' ORDER BY uploadedAt DESC"
    return createFlow(__db, false, arrayOf("books")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, query)
        _argIndex = 2
        _stmt.bindText(_argIndex, query)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfAuthor: Int = getColumnIndexOrThrow(_stmt, "author")
        val _columnIndexOfUploaderEmail: Int = getColumnIndexOrThrow(_stmt, "uploaderEmail")
        val _columnIndexOfUploaderName: Int = getColumnIndexOrThrow(_stmt, "uploaderName")
        val _columnIndexOfFileName: Int = getColumnIndexOrThrow(_stmt, "fileName")
        val _columnIndexOfFilePath: Int = getColumnIndexOrThrow(_stmt, "filePath")
        val _columnIndexOfFileType: Int = getColumnIndexOrThrow(_stmt, "fileType")
        val _columnIndexOfFileSizeBytes: Int = getColumnIndexOrThrow(_stmt, "fileSizeBytes")
        val _columnIndexOfUploadedAt: Int = getColumnIndexOrThrow(_stmt, "uploadedAt")
        val _result: MutableList<BookEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BookEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpAuthor: String
          _tmpAuthor = _stmt.getText(_columnIndexOfAuthor)
          val _tmpUploaderEmail: String
          _tmpUploaderEmail = _stmt.getText(_columnIndexOfUploaderEmail)
          val _tmpUploaderName: String
          _tmpUploaderName = _stmt.getText(_columnIndexOfUploaderName)
          val _tmpFileName: String
          _tmpFileName = _stmt.getText(_columnIndexOfFileName)
          val _tmpFilePath: String
          _tmpFilePath = _stmt.getText(_columnIndexOfFilePath)
          val _tmpFileType: String
          _tmpFileType = _stmt.getText(_columnIndexOfFileType)
          val _tmpFileSizeBytes: Long
          _tmpFileSizeBytes = _stmt.getLong(_columnIndexOfFileSizeBytes)
          val _tmpUploadedAt: Long
          _tmpUploadedAt = _stmt.getLong(_columnIndexOfUploadedAt)
          _item = BookEntity(_tmpId,_tmpTitle,_tmpAuthor,_tmpUploaderEmail,_tmpUploaderName,_tmpFileName,_tmpFilePath,_tmpFileType,_tmpFileSizeBytes,_tmpUploadedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun countByUploader(email: String): Int {
    val _sql: String = "SELECT COUNT(*) FROM books WHERE uploaderEmail = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, email)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun countAll(): Int {
    val _sql: String = "SELECT COUNT(*) FROM books"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
