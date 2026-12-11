package com.ritwikg.messageinajar.ui

import com.ritwikg.messageinajar.data.Mood

fun moodLabel(mood: Mood): String = mood.name.lowercase().replaceFirstChar { it.uppercase() }
