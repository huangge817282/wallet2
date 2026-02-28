package com.project.cashwallet.ui.auth.activity

import com.didi.drouter.annotation.Router
import com.project.cashwallet.R
import com.project.cashwallet.BR
import com.project.cashwallet.app.toast
import com.project.cashwallet.bean.AuthEvent
import com.project.cashwallet.ui.auth.vm.AuthVM
import com.project.cashwallet.databinding.AcLoginBinding
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import org.greenrobot.eventbus.EventBus

@Router(path = "/auth")
class AuthActivity : BaseMvvmActivity<AcLoginBinding, AuthVM>() {
    override fun getLayoutId(): Int = R.layout.ac_login

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<AuthVM> = AuthVM::class.java

    override fun onBindingReady() {
        super.onBindingReady()
        adjustPaddingStatusBar(binding.layContent)
    }

    override fun onViewModelReady() {
        viewModel.isAgree.observe(this) { binding.ivAgree.isSelected = it }

        binding.tvLogin.setOnClickListener {
            viewModel.login {
                EventBus.getDefault().post(AuthEvent(true))
                toast(it.message ?: "", onDismiss = { finish() })
            }
        }
    }

    override fun isImmersionBarEnabled() = true
}