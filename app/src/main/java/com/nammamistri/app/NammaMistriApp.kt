package com.nammamistri.app

import android.app.Application
import android.content.Context
import com.nammamistri.app.core.utils.LocaleHelper
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NammaMistriApp : Application() {

    override fun attachBaseContext(base: Context) {
        // Apply saved language when app starts
        val prefs = base.getSharedPreferences("language_prefs", Context.MODE_PRIVATE)
        val lang  = prefs.getString("language", "en") ?: "en"
        super.attachBaseContext(LocaleHelper.setLocale(base, lang))
    }
}