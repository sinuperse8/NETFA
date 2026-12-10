package com.netfa.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.netfa.app.data.AccentChoice
import com.netfa.app.data.NetfaSettings
import com.netfa.app.data.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NetfaViewModel(private val repository: SettingsRepository) : ViewModel() {
    val settings = repository.settings.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), NetfaSettings()
    )

    fun finishOnboarding() = viewModelScope.launch { repository.setOnboardingComplete(true) }
    fun setAccent(value: AccentChoice) = viewModelScope.launch { repository.setAccent(value) }
    fun setBlurEnabled(value: Boolean) = viewModelScope.launch { repository.setBlurEnabled(value) }
    fun setBlurStrength(value: Float) = viewModelScope.launch { repository.setBlurStrength(value) }
    fun setAnimationsEnabled(value: Boolean) = viewModelScope.launch { repository.setAnimationsEnabled(value) }
    fun setHapticsEnabled(value: Boolean) = viewModelScope.launch { repository.setHapticsEnabled(value) }

    companion object {
        fun factory(repository: SettingsRepository) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                NetfaViewModel(repository) as T
        }
    }
}
