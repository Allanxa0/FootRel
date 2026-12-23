package com.footrel.app.data

/** Sample content in both app languages. Backend: the server will return text already localized. */
data class LocalizedText(val es: String, val en: String) {
    fun get(language: String): String = if (language == "en") en else es
}
