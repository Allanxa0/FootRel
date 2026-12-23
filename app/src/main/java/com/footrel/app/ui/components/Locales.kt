package com.footrel.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale

/** Locale matching the strings on screen: English, or Spanish as the default resources. */
@Composable
fun appLocale(): Locale =
    if (LocalConfiguration.current.locales[0].language == "en") Locale.ENGLISH else Locale.forLanguageTag("es")
