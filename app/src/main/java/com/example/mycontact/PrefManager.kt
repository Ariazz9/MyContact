package com.example.mycontact

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class PrefManager private constructor(context: Context){
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        PREF_FILENAME,
        Context.MODE_PRIVATE
    )

    companion object{
        private const val PREF_FILENAME = "AuthAppPref"
        private const val KEY_IS_LOGGED_IN = "isLoggedIn"
        private const val KEY_USERNAME = "username"
        private const val KEY_PASS = "password"

        @Volatile
        private var instance: PrefManager? = null

        fun getInstance(context: Context): PrefManager {
            return instance ?: synchronized(lock = this){
                instance ?: PrefManager(context.applicationContext).also{
                    instance = it
                }
            }
        }

    }

    fun setLoggedIn(isLoggedIn: Boolean) {
        sharedPreferences.edit {
            putBoolean(KEY_IS_LOGGED_IN, isLoggedIn)
        }
    }

    fun isLoggedIn(): Boolean {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun saveUsername(username: String) {
        sharedPreferences.edit {
            putString(KEY_USERNAME, username)
        }
    }

    fun getUsername(): String {
        return sharedPreferences.getString(KEY_USERNAME, "") ?: ""
    }
}