package com.example.myfirstapplication.analytics

import android.content.Context
import android.os.Bundle
import com.example.myfirstapplication.data.UserIdProvider
import com.example.myfirstapplication.di.ApplicationContext
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppEventLogger @Inject constructor(
    @ApplicationContext context: Context,
    private val userIdProvider: UserIdProvider
) {
    private val appContext = context.applicationContext
    private var firebaseAvailable = false

    fun initialize() {
        firebaseAvailable = FirebaseApp.getApps(appContext).isNotEmpty() ||
            FirebaseApp.initializeApp(appContext) != null

        if (!firebaseAvailable) return

        val userId = userIdProvider.getUserId()
        FirebaseCrashlytics.getInstance().setUserId(userId)
        FirebaseCrashlytics.getInstance().setCustomKey("user_id", userId)
        FirebaseAnalytics.getInstance(appContext).setUserId(userId)
    }

    fun logScreenTransition(from: String?, to: String) {
        logCrashlytics("screen_transition: ${from ?: "app_start"} -> $to")
        logAnalytics(
            FirebaseAnalytics.Event.SCREEN_VIEW,
            Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, to)
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, to)
                putString("previous_screen", from ?: "app_start")
            }
        )
    }

    fun logAppInfoShown() {
        logCrashlytics("app_info_shown")
        logAnalytics("app_info_shown", Bundle.EMPTY)
    }

    fun logAppInfoAccepted() {
        logCrashlytics("app_info_accepted")
        logAnalytics("app_info_accepted", Bundle.EMPTY)
    }

    fun logPushReceived(kind: String, title: String) {
        logCrashlytics("push_received: kind=$kind title=$title")
        logAnalytics(
            "push_received",
            Bundle().apply {
                putString("kind", kind)
                putString("title", title)
            }
        )
    }

    fun logMessagingTokenRefreshed() {
        logCrashlytics("fcm_token_refreshed")
    }

    private fun logCrashlytics(message: String) {
        if (!firebaseAvailable) return
        FirebaseCrashlytics.getInstance().log(message)
    }

    private fun logAnalytics(name: String, params: Bundle) {
        if (!firebaseAvailable) return
        FirebaseAnalytics.getInstance(appContext).logEvent(name, params)
    }
}
