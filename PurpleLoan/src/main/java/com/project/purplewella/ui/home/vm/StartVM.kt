package com.project.purplewella.ui.home.vm

import android.os.Bundle
import androidx.lifecycle.MutableLiveData
import com.project.purplewella.app.api
import com.project.purplewella.app.subscribe
import com.project.purplewella.bean.LanguageSetting
import com.project.purplewella.bean.PayChannel
import com.project.lib.base.ui.mvvm.viewmodel.BaseBundleViewModel
import com.project.lib.net.exception.ApiException
import com.project.purplewella.app.FIAT_SYMBOL
import com.project.purplewella.bean.CurrentOrder
import com.project.purplewella.net.ApiListener

class StartVM(bundle: Bundle?) : BaseBundleViewModel(bundle) {

    val languageSetting = MutableLiveData<LanguageSetting>()
    val payTarget = MutableLiveData<PayChannel>()

/*    fun getLanguage() {
//        subscribe(api().getLanguage()) { setValue(languageSetting, it) }
        getLanguage(false)
    }*/

    fun getPayTarget(success: (result: PayChannel) -> Unit) {
        subscribe(api().getPayChannel()) { success(it) }
    }

    fun getLanguage(showLoading: Boolean = false) {
        subscribe(api().getLanguage(), object : ApiListener<LanguageSetting>(if (showLoading) this else null) {
            override fun onSuccess(result: LanguageSetting) {

                setValue(languageSetting, result)
            }
            override fun onFailed(e: ApiException?) {
                super.onFailed(e)
//                if (!isLogin())
                setValue(languageSetting, null)
            }
        })
    }

    fun getPayTarget(showLoading: Boolean = false) {
        subscribe(api().getPayChannel(), object : ApiListener<PayChannel>(if (showLoading) this else null) {
            override fun onSuccess(result: PayChannel) {

                setValue(payTarget, result)
            }
            override fun onFailed(e: ApiException?) {
                super.onFailed(e)
//                if (!isLogin())
                setValue(payTarget, null)
            }
        })
    }

}
