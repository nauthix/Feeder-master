package com.nononsenseapps.feeder.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * Wraps [base] in a context that forces the Spanish locale.
 * Call from both Application.attachBaseContext and Activity.attachBaseContext.
 */
fun applySpanishLocale(base: Context): Context {
    val locale = Locale("es")
    Locale.setDefault(locale)
    val config = Configuration(base.resources.configuration)
    config.setLocale(locale)
    return base.createConfigurationContext(config)
}
