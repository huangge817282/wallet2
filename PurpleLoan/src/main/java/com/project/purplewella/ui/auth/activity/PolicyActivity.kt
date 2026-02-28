package com.project.purplewella.ui.auth.activity

import android.os.Bundle
import android.text.Html
import com.didi.drouter.annotation.Router
import com.project.purplewella.R
import com.project.purplewella.databinding.AcPolicyBinding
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
                paddingTop,
                paddingEnd,
                paddingBottom
            )
        }
    }

    override fun initContent(savedInstanceState: Bundle?) {
        binding.tvPolicyContent.text =Html.fromHtml(getString(R.string.privacy_policy_context))
    }

    override fun onContentReady() {
    }

    override fun isImmersionBarEnabled() = true
}