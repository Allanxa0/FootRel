package com.footrel.app.ui.components

import android.content.Context
import android.content.res.Configuration
import com.footrel.app.data.AppLanguage
import java.util.Locale

/** A context that resolves resources in [language], or this one when it follows the device. */
fun Context.withLanguage(language: AppLanguage): Context {
    val tag = language.tag ?: return this
    val config = Configuration(resources.configuration)
    config.setLocale(Locale.forLanguageTag(tag))
    return createConfigurationContext(config)
}
