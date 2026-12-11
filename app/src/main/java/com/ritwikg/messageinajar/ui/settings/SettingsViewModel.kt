package com.ritwikg.messageinajar.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ritwikg.messageinajar.MessageInAJarApp
import com.ritwikg.messageinajar.settings.AppSettings
import com.ritwikg.messageinajar.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repo: SettingsRepository) : ViewModel() {

    val settings: StateFlow<AppSettings?> =
        repo.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun update(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { repo.update(transform) }
    }

    fun setSyncToCloud(on: Boolean) = update { it.copy(syncToCloud = on) }
    fun setDailyReminder(on: Boolean) = update { it.copy(dailyReminder = on) }
    fun setReminderMinuteOfDay(minute: Int) = update { it.copy(reminderMinuteOfDay = minute) }
    fun setDailyPrompts(on: Boolean) = update { it.copy(dailyPrompts = on) }
    fun setBottleAlerts(on: Boolean) = update { it.copy(bottleAlerts = on) }
    fun setAppLock(on: Boolean) = update { it.copy(appLock = on) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as MessageInAJarApp
                SettingsViewModel(app.container.settings)
            }
        }
    }
}
