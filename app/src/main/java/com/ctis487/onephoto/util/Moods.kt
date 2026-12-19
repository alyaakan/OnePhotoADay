package com.ctis487.onephoto.util

// Mood options shown as chips. Stored in Room as the key (e.g. "happy").
object Moods {
    val keys = listOf("happy", "calm", "excited", "tired", "sad")

    fun emoji(mood: String): String = when (mood) {
        "happy" -> "😊"
        "calm" -> "😌"
        "excited" -> "🤩"
        "tired" -> "😴"
        "sad" -> "😢"
        else -> "📷"
    }

    fun label(mood: String): String =
        if (mood.isEmpty()) "No mood" else emoji(mood) + " " + mood.replaceFirstChar { it.uppercase() }
}
