package com.example.sipengembangandiridtedi.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.sipengembangandiridtedi.data.Profil

/**
 * Penyimpanan data internal berbasis SharedPreferences untuk sesi login (token Sanctum & profil user).
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveSession(
        token: String,
        userId: Int,
        nama: String,
        email: String,
        prodi: String,
        role: String,
    ) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_NAMA, nama)
            .putString(KEY_EMAIL, email)
            .putString(KEY_PRODI, prodi)
            .putString(KEY_ROLE, role)
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun getEmail(): String = prefs.getString(KEY_EMAIL, "") ?: ""

    fun getProfil(): Profil? {
        val nama = prefs.getString(KEY_NAMA, null) ?: return null
        val prodi = prefs.getString(KEY_PRODI, "-") ?: "-"
        val role = prefs.getString(KEY_ROLE, "dosen") ?: "dosen"
        return Profil(nama = nama, prodi = prodi, role = role)
    }

    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREF_NAME = "dtedi_session_prefs"
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_NAMA = "user_nama"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_PRODI = "user_prodi"
        private const val KEY_ROLE = "user_role"
    }
}
