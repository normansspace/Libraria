package com.libraria.app.data.repository

import android.content.Context
import android.net.Uri
import com.google.firebase.database.FirebaseDatabase
import com.libraria.app.data.db.UserDao
import com.libraria.app.data.db.UserEntity
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

class UserRepository(
    private val userDao: UserDao,
    private val context: Context
) {

    private val firebaseDatabase = FirebaseDatabase.getInstance().getReference("users")

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun encodeEmail(email: String): String {
        return email.replace(".", ",").replace("@", "-")
    }

    suspend fun saveProfilePhoto(email: String, uri: Uri): String {
        val avatarsDir = File(context.filesDir, "avatars").also { it.mkdirs() }
        val fileName = "${encodeEmail(email)}_avatar.jpg"
        val destFile = File(avatarsDir, fileName)

        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output)
            }
        } ?: throw IllegalStateException("Cannot open avatar stream")

        val path = destFile.absolutePath
        userDao.updateProfilePhoto(email, path)
        
        firebaseDatabase.child(encodeEmail(email)).child("photoPath").setValue(path)
        
        return path
    }

    suspend fun saveAvatarResource(email: String, resName: String): String {
        userDao.updateProfilePhoto(email, "res:$resName")
        firebaseDatabase.child(encodeEmail(email)).child("photoPath").setValue("res:$resName")
        return "res:$resName"
    }

    suspend fun getProfilePhotoPath(email: String): String? {
        return userDao.getProfilePhotoPath(email)
    }

    /** Updates the password for the given email in both local and remote databases */
    suspend fun resetPassword(email: String, newPassword: String): Boolean {
        val user = userDao.getUserByEmail(email.trim().lowercase()) ?: return false
        val newHash = hashPassword(newPassword)
        
        // Update local
        userDao.updateUser(user.copy(passwordHash = newHash))
        
        // Firebase doesn't store the password hash (only local for login),
        // but if we ever sync hashes to cloud, we'd do it here.
        // For now, we just track that a reset happened remotely.
        firebaseDatabase.child(encodeEmail(email)).child("lastPasswordReset").setValue(System.currentTimeMillis())
        
        return true
    }

    /** Returns the user on success, null if email already taken, throws on other errors */
    suspend fun registerUser(name: String, email: String, password: String): UserEntity? {
        if (userDao.emailExists(email) > 0) return null
        
        val user = UserEntity(
            email = email.trim().lowercase(),
            name = name.trim(),
            passwordHash = hashPassword(password)
        )
        
        // Save locally
        userDao.insertUser(user)
        
        // Save to Firebase (Remote Database)
        val remoteUser = mapOf(
            "name" to user.name,
            "email" to user.email,
            "createdAt" to System.currentTimeMillis(),
            "lastLogin" to System.currentTimeMillis()
        )
        firebaseDatabase.child(encodeEmail(user.email)).setValue(remoteUser)
        
        return user
    }

    /** Returns the user on success, null if credentials are wrong */
    suspend fun loginUser(email: String, password: String): UserEntity? {
        val user = userDao.getUserByEmail(email.trim().lowercase()) ?: return null
        
        if (user.passwordHash == hashPassword(password)) {
            // Update login details in Remote Database
            firebaseDatabase.child(encodeEmail(user.email))
                .child("lastLogin")
                .setValue(System.currentTimeMillis())
            
            return user
        }
        return null
    }
}
