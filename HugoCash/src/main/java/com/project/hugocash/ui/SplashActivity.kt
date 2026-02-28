package com.project.hugocash.ui

import android.content.Intent
import android.os.Bundle
import com.project.hugocash.R
import com.project.hugocash.app.AppRouter
import com.project.hugocash.databinding.AcSplashBinding
import com.project.lib.base.ui.BaseActivity
import com.project.lib.rx.RxBaseObserver
import com.project.lib.rx.RxHelper

class SplashActivity : BaseActivity<AcSplashBinding>() {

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

    override fun onBindingReady() = Unit

    override fun initContent(savedInstanceState: Bundle?) {
        binding.tvSkip.apply { text = getString(R.string.splash_skip, 3) }.setOnClickListener {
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

    override fun isImmersionBarEnabled(): Boolean = true

    override fun onContentReady() = Unit

    override fun onRetry() = Unit
}