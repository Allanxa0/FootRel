package com.footrel.app.data

import java.text.Normalizer

private val Accents = Regex("\\p{Mn}+")

/** Lowercase without accents, so "Atletico" finds "Atlético". */
fun String.plain(): String = Normalizer.normalize(this, Normalizer.Form.NFD).replace(Accents, "").lowercase()
