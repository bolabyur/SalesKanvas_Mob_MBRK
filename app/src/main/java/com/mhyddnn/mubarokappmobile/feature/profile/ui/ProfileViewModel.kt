package com.mhyddnn.mubarokappmobile.feature.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mhyddnn.mubarokappmobile.core.datastore.SettingsManager
import com.mhyddnn.mubarokappmobile.core.datastore.ThemeMode
import com.mhyddnn.mubarokappmobile.feature.auth.domain.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val settingsManager: SettingsManager,
) : ViewModel() {
    val session = authRepository.session

    fun toggleTheme(currentDark: Boolean) {
        viewModelScope.launch {
            settingsManager.setThemeMode(if (currentDark) ThemeMode.LIGHT else ThemeMode.DARK)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}