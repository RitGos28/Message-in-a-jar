package com.ritwikg.messageinajar.ui.write

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ritwikg.messageinajar.MessageInAJarApp
import com.ritwikg.messageinajar.data.JarRepository
import com.ritwikg.messageinajar.data.Mood
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

const val MAX_NOTE_LENGTH = 500

data class WriteState(
    val day: LocalDate,
    val jarId: Long? = null,
    val text: String = "",
    val mood: Mood? = null,
    val saving: Boolean = false,
) {
    val loaded: Boolean get() = jarId != null
}

class WriteViewModel(private val jars: JarRepository) : ViewModel() {

    private val _state = MutableStateFlow(WriteState(LocalDate.now()))
    val state: StateFlow<WriteState> = _state.asStateFlow()

    /** Reloads today's note. Called each time the Write screen is entered. */
    fun load() {
        val today = LocalDate.now()
        _state.value = WriteState(today)
        viewModelScope.launch {
            val jar = jars.personalJar(today.year)
            val existing = jars.entryFor(jar.id, today).first()
            _state.update {
                if (it.day != today || it.loaded) it
                else it.copy(jarId = jar.id, text = existing?.text ?: it.text, mood = existing?.mood ?: it.mood)
            }
        }
    }

    fun setText(text: String) = _state.update { it.copy(text = text.take(MAX_NOTE_LENGTH)) }

    fun setMood(mood: Mood?) = _state.update { it.copy(mood = mood) }

    fun save(onSaved: () -> Unit) {
        val s = _state.value
        val jarId = s.jarId ?: return
        if (s.saving || s.text.isBlank()) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            try {
                jars.saveDay(jarId, s.day, s.text.trim(), s.mood)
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
                WriteViewModel(app.container.jars)
            }
        }
    }
}
