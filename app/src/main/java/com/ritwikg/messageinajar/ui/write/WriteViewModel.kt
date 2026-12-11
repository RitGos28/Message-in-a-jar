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
class WriteViewModel(private val jars: JarRepository) : ViewModel() {

    private val _state = MutableStateFlow(WriteState(LocalDate.now()))
    val state: StateFlow<WriteState> = _state.asStateFlow()

    /** Starts a fresh note. Called each time the Write screen is entered. */
    fun reset() {
        _state.value = WriteState(LocalDate.now())
    }

    fun setText(text: String) = _state.update { it.copy(text = text.take(MAX_NOTE_LENGTH)) }

    fun setMood(mood: Mood?) = _state.update { it.copy(mood = mood) }

    fun save(onSaved: () -> Unit) {
        val s = _state.value
        if (s.saving || s.text.isBlank()) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            try {
                val jar = jars.personalJar(s.day.year)
                jars.addNote(jar.id, s.day, s.text.trim(), s.mood)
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
                WriteViewModel(app.container.jars)
            }
        }
    }
}
