package com.project.cashwallet.ui.home.vm

import android.os.Bundle
import android.view.View
import androidx.lifecycle.MutableLiveData
import com.blankj.utilcode.util.NetworkUtils
import com.project.cashwallet.app.Application
import com.project.cashwallet.app.FIAT_SYMBOL
import com.project.cashwallet.app.api
import com.project.cashwallet.app.isLogin
import com.project.cashwallet.app.subscribe
import com.project.cashwallet.bean.AuthEvent
import com.project.cashwallet.bean.ContactResult
import com.project.cashwallet.bean.CurrentOrder
import com.project.cashwallet.bean.PayChannel
import com.project.cashwallet.net.ApiListener
import com.project.lib.base.ui.mvvm.viewmodel.BaseBundleViewModel
import com.project.lib.net.exception.ApiException
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

class HomeVM(bundle: Bundle?) : BaseBundleViewModel(bundle),
    NetworkUtils.OnNetworkStatusChangedListener {

    val currentOrder = MutableLiveData<CurrentOrder>()
    val pendingPos = MutableLiveData<Int>()
    val userName = MutableLiveData<String>()
    val langItemVisible = MutableLiveData(Application.instance.supportLang.size > 1)

    init {
        if (!NetworkUtils.isRegisteredNetworkStatusChangedListener(this)) {
            NetworkUtils.registerNetworkStatusChangedListener(this)
        }
        updateUserName()
    }

    fun loan() {
        subscribe(api().reLoan().flatMap { api().currentOrder() }) { setValue(currentOrder, it) }
    }

    fun currentOrder(showLoading: Boolean = true) {
        subscribe(
            api().currentOrder(),
            object : ApiListener<CurrentOrder>(if (showLoading) this else null) {
                override fun onSuccess(result: CurrentOrder){
                    FIAT_SYMBOL = result.currency_symbol
                    setValue(currentOrder, result)
                }
                override fun onFailed(e: ApiException?) {
                    super.onFailed(e)
                    if (!isLogin()) setValue(currentOrder, null)
                }
            })
    }

    //    fun getPayLink(success: (String) -> Unit) {
//        subscribe(api().queryPayLink(currentOrder.value?.bill?.oid ?: return)) { success(it.data ?: return@subscribe) }
//    }

    fun signOut(v: View) {
        subscribe(api().logout()) {
            Application.instance.logout()
            setValue(pendingPos, 0)
        }
    }

    override val isRegisterEventBus = true

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onAuthChanged(event: AuthEvent) {
        if (!event.isLogin) currentOrder(false)

        updateUserName()
    }

    fun updateUserName() {
//        setValue(userName, Application.instance.getUser()?.telnum)
        setValue(userName, Application.instance.getUser())
    }

    override fun onDisconnected() {
    }

    override fun onConnected(networkType: NetworkUtils.NetworkType?) {
        currentOrder(true)
    }

    fun contact(success: (result: ContactResult) -> Unit) {
        subscribe(api().contact()) { success(it.data ?: return@subscribe) }
    }

    override fun onCleared() {
        super.onCleared()
        if (NetworkUtils.isRegisteredNetworkStatusChangedListener(this)) {
            NetworkUtils.unregisterNetworkStatusChangedListener(this)
        }
    }
}