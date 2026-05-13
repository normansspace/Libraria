package com.libraria.app.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class UserAccount(val email: String, val name: String)

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("libraria_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_CURRENT_EMAIL = "user_email"
        private const val KEY_CURRENT_NAME  = "user_name"
        private const val KEY_ACCOUNTS      = "saved_accounts"
    }

    fun saveSession(email: String, name: String) {
        // Save current session
        prefs.edit()
            .putString(KEY_CURRENT_EMAIL, email)
            .putString(KEY_CURRENT_NAME, name)
            .apply()

        // Add to saved accounts list
        val accounts = getSavedAccounts().toMutableList()
        if (accounts.none { it.email == email }) {
            accounts.add(UserAccount(email, name))
            saveAccountsList(accounts)
        }
    }

    fun getEmail(): String? = prefs.getString(KEY_CURRENT_EMAIL, null)
    fun getName(): String?  = prefs.getString(KEY_CURRENT_NAME, null)

    fun isLoggedIn(): Boolean = getEmail() != null

    fun getSavedAccounts(): List<UserAccount> {
        val json = prefs.getString(KEY_ACCOUNTS, null) ?: return emptyList()
        return try {
            val array = JSONArray(json)
            List(array.length()) { i ->
                val obj = array.getJSONObject(i)
                UserAccount(obj.getString("email"), obj.getString("name"))
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveAccountsList(accounts: List<UserAccount>) {
        val array = JSONArray()
        accounts.forEach {
            val obj = JSONObject()
            obj.put("email", it.email)
            obj.put("name", it.name)
            array.put(obj)
        }
        prefs.edit().putString(KEY_ACCOUNTS, array.toString()).apply()
    }

    fun switchAccount(email: String) {
        val account = getSavedAccounts().find { it.email == email } ?: return
        prefs.edit()
            .putString(KEY_CURRENT_EMAIL, account.email)
            .putString(KEY_CURRENT_NAME, account.name)
            .apply()
    }

    fun removeAccount(email: String) {
        val accounts = getSavedAccounts().filter { it.email != email }
        saveAccountsList(accounts)
        
        if (getEmail() == email) {
            if (accounts.isNotEmpty()) {
                switchAccount(accounts.first().email)
            } else {
                clearSession()
            }
        }
    }

    fun clearSession() {
        prefs.edit().remove(KEY_CURRENT_EMAIL).remove(KEY_CURRENT_NAME).apply()
    }
    
    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
