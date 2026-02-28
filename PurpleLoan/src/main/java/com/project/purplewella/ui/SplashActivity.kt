package com.project.purplewella.ui

import android.content.Intent
import android.os.Bundle
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.lib.rx.RxBaseObserver
import com.project.lib.rx.RxHelper
import com.project.lib.util.LocaleUtil
import com.project.lib.util.SPUtils
import com.project.purplewella.BR
import com.project.purplewella.R
import com.project.purplewella.app.AppRouter
import com.project.purplewella.app.Application
import com.project.purplewella.app.ConstantKey
import com.project.purplewella.bean.LanguageOption
import com.project.purplewella.databinding.AcSplashBinding
import com.project.purplewella.ui.home.vm.StartVM
import org.json.JSONObject


class SplashActivity : BaseMvvmActivity<AcSplashBinding, StartVM>() {

    private val countDownObserver = object : RxBaseObserver<Long>() {
        override fun onNext(t: Long) {
            binding.tvSkip.text = getString(R.string.splash_skip, t)
        }

        override fun onComplete() {
            super.onComplete()
            AppRouter.home(this@SplashActivity)
            finish()
        }
    }

    override fun getLayoutId(): Int = R.layout.ac_splash

    override fun initContent(savedInstanceState: Bundle?) {
        val props = JSONObject()
        props.put("Splash", "启动")
        Application.instance.mp.track("启动app", props)

        binding.tvSkip.apply { text = getString(R.string.splash_skip, 2) }.setOnClickListener {
            countDownObserver.dispose()
            AppRouter.home(this@SplashActivity)
            finish()
        }

        if (!isTaskRoot) {
            if (intent?.hasCategory(Intent.CATEGORY_LAUNCHER) == true && Intent.ACTION_MAIN == intent?.action) {
                finish()
                return
            }
        } else {
            RxHelper.countdownTimer(3, this, countDownObserver)
        }


    }

    override fun getVariableId(): Int = BR.model

    override fun isImmersionBarEnabled(): Boolean = true

    override fun getViewModelClass(): Class<StartVM> = StartVM::class.java

    override fun onBindingReady() {
        super.onBindingReady()
    }

    override fun onViewModelReady() {
        val isOPen = SPUtils.getInstance(Application.instance).getBoolean("is_first_open")
        viewModel.languageSetting.observe(this) {
            if (it != null) {

                SPUtils.getInstance(Application.instance)
                    .put(ConstantKey.DEFAULT_LANGUAGE, it.default)

                SPUtils.getInstance(Application.instance)
                    .put(ConstantKey.CURRENCY_SYMBOL, it.currencyType)
                Application.instance.setLoanAmount(it.loanAmount)
//
//                if ("English" != it.target && !isOPen) {
//                    val lang: LanguageOption = transferLanguageOption(it.default)
//                    Application.instance.defaultLang = lang.langMark()
//                    SPUtils.getInstance(Application.instance).put("is_first_open", true)
//                }

            }

        }

    }

    private fun transferLanguageOption(target: String?): LanguageOption {
        return when (target) {
            "Spanish" -> LanguageOption(LocaleUtil.LOCALE_ES_SPANISH, "México", 0)
            "Filipino" -> LanguageOption(LocaleUtil.LOCALE_TL_TAGALOG, "Tagalog", 0)
            "Hindi" -> LanguageOption(LocaleUtil.LOCAL_HI_INDIAN, "भारत", 0)
            else -> LanguageOption(LocaleUtil.LOCALE_ENGLISH, "English", 0)
        }
    }


    override fun onResume() {
        super.onResume()
        viewModel.getLanguage()
    }

}