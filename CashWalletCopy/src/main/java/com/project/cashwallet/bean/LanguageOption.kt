package com.project.cashwallet.bean

import com.project.lib.base.Proguard
import com.project.lib.util.LocaleUtil
import java.util.Locale

data class LanguageOption(private val locale: Locale, val displayTxt: String, val iconId: Int) : Proguard {
    fun langMark(): String = locale.run {
        LocaleUtil.saveUserLocale(this)
        language + if (country.isNullOrBlank()) "" else "_${country}"
    }
}
