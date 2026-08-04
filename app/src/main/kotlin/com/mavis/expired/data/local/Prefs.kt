package com.mavis.expired.data.local

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class Prefs @Inject constructor(
    @ApplicationContext context: Context
) {
    private val sp: SharedPreferences = context.getSharedPreferences("expired_prefs", Context.MODE_PRIVATE)

    var permissionOnboardShown: Boolean
        get() = sp.getBoolean(KEY_PERMISSION_ONBOARD_SHOWN, false)
        set(value) = sp.edit().putBoolean(KEY_PERMISSION_ONBOARD_SHOWN, value).apply()

    companion object {
        private const val KEY_PERMISSION_ONBOARD_SHOWN = "permission_onboard_shown"
    }
}
