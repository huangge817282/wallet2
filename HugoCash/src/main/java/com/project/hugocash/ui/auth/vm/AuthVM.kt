package com.project.hugocash.ui.auth.vm

import android.os.Bundle
import android.view.View
import androidx.lifecycle.MutableLiveData
import com.blankj.utilcode.util.GsonUtils
import com.project.hugocash.R
import com.project.hugocash.app.AppRouter
import com.project.hugocash.app.Application
import com.project.hugocash.app.api
import com.project.hugocash.app.subscribe
import com.project.hugocash.bean.ApiResponse
import com.project.hugocash.bean.SignInResult
import com.project.lib.base.ui.mvvm.viewmodel.BaseBundleViewModel

class AuthVM(bundle: Bundle?) : BaseBundleViewModel(bundle) {

    val isAgree = MutableLiveData(true)

//    val phone = MutableLiveData("8918634293")
    val phone = MutableLiveData("")

    //    val phone = MutableLiveData("")
    val code = MutableLiveData("")


    fun agreeToggle() = setValue(isAgree, !isAgree.value!!)
    fun policy(v: View) = com.project.hugocash.app.AppRouter.policy(v.context)

    //    fun login(success: (ApiResponse<SignInResult>) -> Unit) {
    fun login(success: (ApiResponse<String>) -> Unit) {
        if (phone.value.isNullOrBlank()) {
            showToast(R.string.tips_input_mobile_num)
            return
        }
        val loginPhone = phone.value
        if (code.value.isNullOrBlank()) {
            showToast(R.string.tips_input_code)
            return
        }

        if (isAgree.value == false) {
            showToast(R.string.tips_agree_policy)
            return
        }

//        subscribe(api().login(phone.value ?: return, code.value ?: return)) {
//            Application.instance.setUser(it.data)
//            success(it)
//        }

        subscribe(api().login(loginPhone ?: return, code.value ?: return)) {
            Application.instance.setUser(loginPhone)
            success(it)
        }
    }

    fun getCode(v: View) {
        if (phone.value.isNullOrBlank()) {
            showToast(R.string.tips_input_mobile_num)
            return
        }
        setValue(code, ((Math.random() * 9 + 1) * 100000).toInt().toString())
    }
}