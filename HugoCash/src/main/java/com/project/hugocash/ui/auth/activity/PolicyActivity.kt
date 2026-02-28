package com.project.hugocash.ui.auth.activity

import android.os.Bundle
import com.didi.drouter.annotation.Router
import com.project.hugocash.R
import com.project.hugocash.databinding.AcPolicyBinding
import com.project.lib.base.ui.BaseActivity
import com.project.lib.util.ViewUtil

@Router(path = "/policy")
class PolicyActivity : BaseActivity<AcPolicyBinding>() {
    override fun getLayoutId(): Int = R.layout.ac_policy

    override fun onBindingReady() {
        binding.ivBack.setOnClickListener { finish() }
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart,
                paddingTop + ViewUtil.getStatusBarHeight(context),
                paddingEnd,
                paddingBottom
            )
        }
    }

    override fun initContent(savedInstanceState: Bundle?) {
    }

    override fun onContentReady() {
    }

    override fun isImmersionBarEnabled() = true
}