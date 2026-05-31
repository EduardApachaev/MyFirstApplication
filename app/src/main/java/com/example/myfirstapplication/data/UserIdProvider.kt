package com.example.myfirstapplication.data

import android.content.Context
import com.example.myfirstapplication.di.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserIdProvider @Inject constructor(
    @ApplicationContext context: Context
) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun getUserId(): String {
        preferences.getString(KEY_USER_ID, null)?.let { return it }

        val userId = UUID.randomUUID().toString()
        preferences.edit()
            .putString(KEY_USER_ID, userId)
            .apply()
        return userId
    }

    private companion object {
        const val PREFERENCES_NAME = "music_finder_user"
        const val KEY_USER_ID = "user_id"
    }
}
