package com.ritwikg.messageinajar.ui.write

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ritwikg.messageinajar.Features
import com.ritwikg.messageinajar.MessageInAJarApp
import com.ritwikg.messageinajar.data.JarRepository
import com.ritwikg.messageinajar.data.Mood
import com.ritwikg.messageinajar.settings.SettingsRepository
import com.ritwikg.messageinajar.ui.Prompts
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

const val MAX_NOTE_LENGTH = 500

data class WriteState(
    val day: LocalDate,
    val text: String = "",
    val mood: Mood? = null,
    val saving: Boolean = false,
)

/** Each visit writes a new note; several a day are allowed. */
class WriteViewModel(
    private val jars: JarRepository,
    settings: SettingsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(WriteState(LocalDate.now()))
    val state: StateFlow<WriteState> = _state.asStateFlow()
    private val timer = WritingTimer()

    /** Today's prompt, the same one Home shows; null when prompts are off. */
    val prompt: StateFlow<String?> =
        combine(_state.map { it.day }.distinctUntilChanged(), settings.settings) { day, s ->
            if (Features.PROMPTS && s.dailyPrompts) Prompts.forDay(day) else null
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Starts a fresh note. Called each time the Write screen is entered. */
    fun reset() {
        _state.value = WriteState(LocalDate.now())
        timer.reset()
    }

    fun setText(text: String) {
        timer.typed(SystemClock.elapsedRealtime())
        _state.update { it.copy(text = text.take(MAX_NOTE_LENGTH)) }
    }

    fun pauseWriting() = timer.pause()

    fun setMood(mood: Mood?) = _state.update { it.copy(mood = mood) }

    fun save(onSaved: () -> Unit) {
        val s = _state.value
        if (s.saving || s.text.isBlank()) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            try {
                val jar = jars.personalJar(s.day.year)
                jars.addNote(jar.id, s.day, s.text.trim(), s.mood, timer.total)
                timer.reset()
                _state.value = WriteState(LocalDate.now())
                onSaved()
            } finally {
                _state.update { it.copy(saving = false) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as MessageInAJarApp
                WriteViewModel(app.container.jars, app.container.settings)
            }
        }
    }
}
