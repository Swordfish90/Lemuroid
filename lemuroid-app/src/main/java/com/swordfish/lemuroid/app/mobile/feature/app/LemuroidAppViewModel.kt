package com.swordfish.lemuroid.app.mobile.feature.app

import android.content.Context
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.common.preferences.SharedPreferencesProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LemuroidAppViewModel(
    private val appContext: Context,
    private val sharedPreferences: SharedPreferencesProvider,
) : ViewModel() {
    class Factory(
        private val appContext: Context,
        private val sharedPreferences: SharedPreferencesProvider,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LemuroidAppViewModel(appContext, sharedPreferences) as T
    }

    fun resetBottomSpace() {
        viewModelScope.launch {
            sharedPreferences.get()
                .edit { putInt(appContext.getString(R.string.pref_key_bottom_space), 0) }
        }
    }

    private val _bottomSpace = MutableStateFlow(0)
    val bottomSpace = _bottomSpace.asStateFlow()

    init {
        viewModelScope.launch {
            sharedPreferences.getFlow()
                .getInt(appContext.getString(R.string.pref_key_bottom_space), 0)
                .asFlow()
                .collect { _bottomSpace.value = it.coerceIn(0, 500) }
        }
    }
}
