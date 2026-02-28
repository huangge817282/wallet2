package com.project.cashwallet.ui.refund.vm

import android.os.Bundle
import androidx.lifecycle.MutableLiveData
import com.project.cashwallet.app.api
import com.project.cashwallet.app.subscribe
import com.project.cashwallet.bean.ApiResponse
import com.project.cashwallet.bean.PayDetailEntity
import com.project.cashwallet.bean.RepayDetail
import com.project.cashwallet.net.ApiListener
import com.project.lib.base.ui.mvvm.viewmodel.BaseBundleViewModel
import com.project.lib.constants.Extra
import com.project.lib.net.exception.ApiException

class PayVM(bundle: Bundle) : BaseBundleViewModel(bundle) {
    val repayDetail = MutableLiveData(bundle.getSerializable(Extra.DATA) as RepayDetail)
    val delayPay = bundle.getBoolean(Extra.PAY_DELAY) as Boolean
    val payDetailEntity = MutableLiveData<PayDetailEntity>()

    fun getRepayUrl(success: (String) -> Any) {
        if (delayPay) {
            subscribe(api().getDelayPayUrl(repayDetail.value?.oid)) {
                success(it.data ?: return@subscribe)
            }
        } else {
            subscribe(api().getPayUrl(repayDetail.value?.oid)) {
                success(it.data ?: return@subscribe)
            }
        }

    }

    fun requestPayDetail(paytype: String, url: String, showLoading: Boolean = true) {
        subscribe(
            api().payTransf(paytype, url),
            object : ApiListener<ApiResponse<PayDetailEntity>>(if (showLoading) this else null) {
                override fun onSuccess(result: ApiResponse<PayDetailEntity>) {
                    if (result.data != null) {
                        setValue(payDetailEntity, result.data)
                    } else {
                        setValue(payDetailEntity, null)
                    }

                }

                override fun onFailed(e: ApiException?) {
                    super.onFailed(e)
                    setValue(payDetailEntity, null)
                }
            })
    }

    fun requestPay(paytype: String) {
        if (delayPay) {
            subscribe(api().getDelayPayUrl(repayDetail.value?.oid)) {
                it.data?.let { it1 -> requestPayDetail(paytype, it1) }
            }
        } else {
            subscribe(api().getPayUrl(repayDetail.value?.oid)) {
                it.data?.let { it1 -> requestPayDetail(paytype, it1) }
            }
        }
    }
}
