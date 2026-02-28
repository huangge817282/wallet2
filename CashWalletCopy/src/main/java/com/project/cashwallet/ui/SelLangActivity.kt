package com.project.cashwallet.ui

import android.os.Bundle
import com.didi.drouter.annotation.Router
import com.project.cashwallet.R
import com.project.cashwallet.app.Application
import com.project.cashwallet.databinding.AcSelLangBinding
import com.project.cashwallet.widget.SelectLangPop
import com.project.lib.base.ui.BaseActivity

@Router(path = "/selLang")
class SelLangActivity : BaseActivity<AcSelLangBinding>() {

    private val langPop by lazy { SelectLangPop(this).apply { setOnDismissListener { finish() } } }

    override fun getLayoutId() = R.layout.ac_sel_lang

    override fun onBindingReady() {
    }

    override fun initContent(savedInstanceState: Bundle?) {
    }

    override fun onContentReady() {
        binding.fragment.apply { postDelayed({ langPop.show(this) }, 300L) }
    }

    override fun isImmersionBarEnabled() = true
}