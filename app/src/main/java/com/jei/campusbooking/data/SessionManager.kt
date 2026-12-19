package com.jei.campusbooking.data

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var userId: Long
        get() = prefs.getLong(KEY_USER_ID, NO_USER)
        set(value) {
            prefs.edit().putLong(KEY_USER_ID, value).apply()
        }

    fun isLoggedIn(): Boolean = userId != NO_USER

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS = "jei_session"
        private const val KEY_USER_ID = "user_id"
        const val NO_USER = -1L
    }
}
