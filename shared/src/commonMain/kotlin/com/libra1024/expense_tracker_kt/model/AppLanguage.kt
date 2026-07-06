package com.libra1024.expense_tracker_kt.model

enum class AppLanguage(val code: String, val nativeName: String) {
    ENGLISH(code = "en", nativeName = "English"),
    SPANISH(code = "es", nativeName = "Español");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.find { it.code == code } ?: SPANISH
        }
    }
}
