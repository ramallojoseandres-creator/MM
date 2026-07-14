package com.senal.tv.ui.settings

import androidx.lifecycle.ViewModel
import com.senal.tv.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {
    fun logout() = authRepository.logout()
}
