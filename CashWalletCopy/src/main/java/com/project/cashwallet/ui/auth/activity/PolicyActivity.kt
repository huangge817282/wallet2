package com.project.cashwallet.ui.auth.activity

import android.os.Bundle
import android.text.Html
import com.didi.drouter.annotation.Router
import com.project.cashwallet.BR
import com.project.cashwallet.R
import com.project.cashwallet.databinding.AcPolicyBinding
import com.project.cashwallet.ui.auth.vm.PolicyVM
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.lib.util.ViewUtil

@Router(path = "/policy")
class PolicyActivity : BaseMvvmActivity<AcPolicyBinding, PolicyVM>() {
    override fun getLayoutId(): Int = R.layout.ac_policy

    override fun initContent(savedInstanceState: Bundle?) {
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

    override fun getVariableId() = BR.model


    override fun isImmersionBarEnabled() = true
    override fun getViewModelClass() = PolicyVM::class.java

    override fun onViewModelReady() {
        binding.tvContent.text = Html.fromHtml(getString(R.string.privacy_policy_context))
    }
}