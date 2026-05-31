package com.example.myfirstapplication.data

import android.content.Context
import com.example.myfirstapplication.di.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun isAppInfoAccepted(): Boolean {
        return preferences.getBoolean(KEY_APP_INFO_ACCEPTED, false)
    }

    fun markAppInfoAccepted() {
        preferences.edit()
            .putBoolean(KEY_APP_INFO_ACCEPTED, true)
            .apply()
    }

    private companion object {
        const val PREFERENCES_NAME = "music_finder_preferences"
        const val KEY_APP_INFO_ACCEPTED = "app_info_accepted"
    }
}
