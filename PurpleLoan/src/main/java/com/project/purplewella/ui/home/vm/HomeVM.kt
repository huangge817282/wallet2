package com.project.purplewella.ui.home.vm

import android.os.Bundle
import android.view.View
import androidx.lifecycle.MutableLiveData
import com.blankj.utilcode.util.NetworkUtils
import com.project.purplewella.app.*
import com.project.purplewella.event.AuthEvent
import com.project.purplewella.bean.ContactResult
import com.project.purplewella.bean.CurrentOrder
import com.project.purplewella.net.ApiListener
import com.project.lib.base.ui.mvvm.viewmodel.BaseBundleViewModel
import com.project.lib.net.exception.ApiException
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import com.project.purplewella.app.subscribe
import com.project.purplewella.bean.LanguageSetting
import com.project.purplewella.bean.PayChannel
import org.json.JSONObject

class HomeVM(bundle: Bundle?) : BaseBundleViewModel(bundle), NetworkUtils.OnNetworkStatusChangedListener {

    val currentOrder = MutableLiveData<CurrentOrder>()
    val pendingPos = MutableLiveData<Int>()
    val userName = MutableLiveData<String>()
    val payTarget = MutableLiveData<PayChannel>()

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
        subscribe(api().currentOrder(), object : ApiListener<CurrentOrder>(if (showLoading) this else null) {
            override fun onSuccess(result: CurrentOrder) {
                setValue(currentOrder, result)
                if(result.username?.isNotEmpty() == true){
                    Application.instance.setUser(result.username)
                    setValue(userName,result.username)
                    Application.instance.mp.track("Account-账号", JSONObject().apply {
                            put("Account-Loan-首页", result.username)
                            put("登录账号", Application.instance.getUser())
                        })
                }
            }
            override fun onFailed(e: ApiException?) {
                super.onFailed(e)
                setValue(currentOrder, null)
                
                // 记录API异常，帮助调试
                try {
                    val errorProps = JSONObject()
                    errorProps.put("errorType", "API Error")
                    errorProps.put("errorMessage", e?.msg ?: "Unknown error")
                    errorProps.put("errorCode", e?.code ?: -1)
                    errorProps.put("endpoint", "Repay/loans")
                    errorProps.put("登录账号", Application.instance.getUser())
                    Application.instance.mp.track("API调用异常", errorProps)
                } catch (je: Exception) {
                    je.printStackTrace()
                }
            }
        })
    }

//    fun contact(success: (result: ContactResult) -> Unit) {
//        subscribe(api().contact()) { success(it.data ?: return@subscribe) }
//    }

    /*fun getLanguage(success: (result: LanguageSetting) -> Unit) {
        subscribe(api().getLanguage()) { success(it ?: return@subscribe) }
    }*/

    fun getPayChannel(success: (result: PayChannel) -> Unit) {
        subscribe(api().getPayChannel()) { success(it) }
    }

    fun getPayTarget(){
        subscribe(api().getPayChannel()) { setValue(payTarget, it) }
    }
//    fun getPayLink(success: (String) -> Unit) {
//        subscribe(api().queryPayLink(currentOrder.value?.bill?.oid ?: return)) { success(it.data ?: return@subscribe) }
//    }

    fun signOut(v: View) {
        val props = JSONObject()
        props.put("Logout", "退出登录")
        props.put("登录账号", Application.instance.getUser())

        subscribe(api().logout()) {
            Application.instance.logout()
            setValue(pendingPos, 0)
        }

        Application.instance.mp.track("退出登录", props)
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

    override fun onCleared() {
        super.onCleared()
        if (NetworkUtils.isRegisteredNetworkStatusChangedListener(this)) {
            NetworkUtils.unregisterNetworkStatusChangedListener(this)
        }
    }
}