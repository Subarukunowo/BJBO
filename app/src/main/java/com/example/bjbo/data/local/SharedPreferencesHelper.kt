package com.example.bjbo.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.bjbo.data.remote.ApiClient

object SharedPreferencesHelper {
    private const val PREFS_NAME = "bjbo_prefs"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_AUTH_TOKEN = "token"
    private const val KEY_POSTINGAN_ID = "postingan_id"
    private const val KEY_FAVORITE_IDS = "favorite_ids"

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveUserPreferences(context: Context, userId: Int, userName: String, token: String) {
        prefs(context).edit {
            putInt(KEY_USER_ID, userId)
            putString(KEY_USER_NAME, userName)
            putString(KEY_AUTH_TOKEN, token)
        }
        ApiClient.authToken = token.takeIf { it.isNotBlank() }
    }

    fun isUserLoggedIn(context: Context): Boolean =
        prefs(context).contains(KEY_USER_ID) && getUserId(context) != -1

    fun getAuthToken(context: Context): String? =
        prefs(context).getString(KEY_AUTH_TOKEN, null)

    fun getUserId(context: Context): Int =
        prefs(context).getInt(KEY_USER_ID, -1)

    fun getUserName(context: Context): String =
        prefs(context).getString(KEY_USER_NAME, "Pengguna") ?: "Pengguna"

    fun clearUserPreferences(context: Context) {
        prefs(context).edit {
            remove(KEY_USER_ID)
            remove(KEY_USER_NAME)
            remove(KEY_AUTH_TOKEN)
        }
        ApiClient.authToken = null
    }

    fun savePostinganId(context: Context, postinganId: Int) {
        prefs(context).edit {
            putInt(KEY_POSTINGAN_ID, postinganId)
        }
    }

    fun getPostinganId(context: Context): Int =
        prefs(context).getInt(KEY_POSTINGAN_ID, -1)

    fun saveFavoriteIds(context: Context, favoriteIds: Set<String>) {
        prefs(context).edit {
            putStringSet(KEY_FAVORITE_IDS, favoriteIds.toSet())
        }
    }

    fun getFavoriteIds(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_FAVORITE_IDS, emptySet())?.toSet() ?: emptySet()

    fun addFavoriteId(context: Context, favoriteId: Int) {
        val updated = getFavoriteIds(context).toMutableSet().apply {
            add(favoriteId.toString())
        }
        saveFavoriteIds(context, updated)
    }

    fun removeFavoriteId(context: Context, favoriteId: Int) {
        val updated = getFavoriteIds(context).toMutableSet().apply {
            remove(favoriteId.toString())
        }
        saveFavoriteIds(context, updated)
    }

    fun isFavoriteId(context: Context, favoriteId: Int): Boolean =
        getFavoriteIds(context).contains(favoriteId.toString())
}
