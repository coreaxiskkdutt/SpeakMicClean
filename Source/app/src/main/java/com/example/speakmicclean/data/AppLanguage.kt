package com.example.speakmicclean.data

/** [tag] is the BCP 47 tag handed to AppCompat; an empty tag follows the system language. */
enum class AppLanguage(val tag: String) {
    SYSTEM(""),
    ENGLISH("en"),
    FRENCH("fr");

    companion object {
        fun fromTag(tag: String): AppLanguage = when {
            tag.startsWith("fr") -> FRENCH
            tag.startsWith("en") -> ENGLISH
            else -> SYSTEM
        }
    }
}
