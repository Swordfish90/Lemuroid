package com.swordfish.lemuroid.lib.preferences

import android.content.Context
import com.fredporciuncula.flow.preferences.FlowSharedPreferences
import com.swordfish.lemuroid.common.preferences.SharedPreferencesProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HarmonySharedPreferencesProvider(
    private val context: Context,
) : SharedPreferencesProvider {
    private val sharedPreferences by lazy { SharedPreferencesHelper.getSharedPreferences(context) }
    private val flowSharedPreferences by lazy { FlowSharedPreferences(sharedPreferences) }

    override suspend fun get() = withContext(Dispatchers.IO) { sharedPreferences }

    override suspend fun getFlow() = withContext(Dispatchers.IO) { flowSharedPreferences }
}
