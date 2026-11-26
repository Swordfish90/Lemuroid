package com.swordfish.lemuroid.common.preferences

import android.content.SharedPreferences
import com.fredporciuncula.flow.preferences.FlowSharedPreferences

fun interface SharedPreferencesProvider {
    suspend fun get(): SharedPreferences

    suspend fun getFlow(): FlowSharedPreferences = FlowSharedPreferences(get())
}
