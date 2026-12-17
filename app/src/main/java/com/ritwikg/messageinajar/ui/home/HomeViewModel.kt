package com.ritwikg.messageinajar.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ritwikg.messageinajar.MessageInAJarApp
import com.ritwikg.messageinajar.Features
import com.ritwikg.messageinajar.data.Entry
import com.ritwikg.messageinajar.data.PastJar
import com.ritwikg.messageinajar.data.JarRepository
import com.ritwikg.messageinajar.settings.SettingsRepository
import com.ritwikg.messageinajar.time.JarCalendar
import com.ritwikg.messageinajar.time.Streak
import com.ritwikg.messageinajar.ui.Prompts
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class HomeState(
    val today: LocalDate,
    val year: Int,
    val dayOfYear: Int,
    val isOpen: Boolean,
    val daysUntilOpen: Long,
    val noteCount: Int,
    val hasToday: Boolean,
    /** Weeks in a row with a note; 0 hides it. */
    val streakWeeks: Int,
    val prompt: String?,
    val pastJars: List<PastJar>,
    /** Only populated while the jar is open. Never exposed while sealed. */
    val revealed: List<Entry>,
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val jars: JarRepository,
    private val settings: SettingsRepository,
) : ViewModel() {

    private val today = MutableStateFlow(LocalDate.now())

    val state: StateFlow<HomeState?> = today
        .flatMapLatest { day ->
            flow { emit(jars.personalJar(day.year)) }
                .flatMapLatest { jar ->
                    combine(jars.entries(jar.id), settings.settings, jars.pastJars(day.year), jars.personalDays()) { entries, s, past, days ->
                        val open = JarCalendar.isOpen(day)
                        HomeState(
                            today = day,
                            year = day.year,
                            dayOfYear = JarCalendar.dayOfYear(day),
                            isOpen = open,
                            daysUntilOpen = JarCalendar.daysUntilOpen(day),
                            noteCount = entries.size,
                            hasToday = entries.any { it.day == day },
                            streakWeeks = if (Features.STREAK) Streak.weeks(days, day) else 0,
                            prompt = if (Features.PROMPTS && s.dailyPrompts) Prompts.forDay(day) else null,
                            pastJars = past,
                            revealed = if (open) entries else emptyList(),
                        )
                    }
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun refreshDate() {
        today.value = LocalDate.now()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as MessageInAJarApp
                HomeViewModel(app.container.jars, app.container.settings)
            }
        }
    }
}
