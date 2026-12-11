package com.ritwikg.messageinajar.ui

import java.time.LocalDate

object Prompts {
    private val all = listOf(
        "Best part of today?",
        "What made you laugh?",
        "Who did you think about?",
        "What surprised you?",
        "What are you grateful for?",
        "What did you learn?",
        "What was hard today?",
        "A small win?",
        "What did you eat that was good?",
        "Where did you go?",
        "What are you looking forward to?",
        "What would you redo?",
        "Something you noticed?",
        "Who helped you?",
        "What song fits today?",
        "What did you finish?",
        "What's on your mind?",
        "A moment to keep?",
        "What did you let go of?",
        "How did you rest?",
    )

    fun forDay(day: LocalDate): String = all[(day.dayOfYear - 1) % all.size]
}
