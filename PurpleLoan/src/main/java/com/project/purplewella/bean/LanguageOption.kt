package com.project.purplewella.bean

import com.project.lib.base.Proguard
import com.project.lib.util.LocaleUtil
import java.util.Locale

data class LanguageOption(private val locale: Locale, val displayTxt: String, var switch: Int) : Proguard {
    fun langMark(): String = locale.run {
        LocaleUtil.saveUserLocale(this)
        language + if (country.isNullOrBlank()) "" else "_${country}"
    }

    fun langStr():String = locale.run {
        LocaleUtil.languageSwitch(language)
    }
}
