package com.project.purplewella.ui.refund.vm

import android.net.Uri
import android.os.Bundle
import androidx.lifecycle.MutableLiveData
import com.blankj.utilcode.util.FileUtils
import com.project.purplewella.R
import com.project.purplewella.app.Application
import com.project.purplewella.app.api
import com.project.purplewella.app.subscribe
import com.project.purplewella.bean.ApiResponse
import com.project.purplewella.bean.RepayDetail
import com.project.purplewella.net.ApiListener
import com.project.purplewella.net.AppApi
import com.project.lib.base.ui.mvvm.viewmodel.BaseBundleViewModel
import com.project.lib.constants.Extra
import com.project.lib.net.exception.ApiException
import com.project.lib.util.ContentHelper
import com.project.purplewella.bean.PayChannel
import com.project.purplewella.bean.PayDetailEntity

class RefundVM(bundle: Bundle) : BaseBundleViewModel(bundle) {

    val oid = bundle.getString(Extra.OID) as String

    val repayDetail = MutableLiveData<RepayDetail>()
    val delayRepayDetail = MutableLiveData<RepayDetail>()
    val payTarget = MutableLiveData<PayChannel>()
    val payDetailEntity = MutableLiveData<PayDetailEntity>()

    /**
     * 正常还款
     */
    fun repayDetail(showLoading: Boolean = false) {
        subscribe(
            api().repayDetail(oid),
            object : ApiListener<RepayDetail>(if (showLoading) this else null) {
                override fun onSuccess(result: RepayDetail) {
                    setValue(repayDetail, result)
                }

                override fun onFailed(e: ApiException?) {
                    super.onFailed(e)
//                if (!isLogin())
                    setValue(repayDetail, null)
                }
            })
    }

    /**
     * 延期还款
     */
    fun delayRepayDetail(showLoading: Boolean = false) {
        subscribe(
            api().delayRepayDetail(oid),
            object : ApiListener<RepayDetail>(if (showLoading) this else null) {
                override fun onSuccess(result: RepayDetail) {
                    setValue(delayRepayDetail, result)
                }

                override fun onFailed(e: ApiException?) {
                    super.onFailed(e)
                    setValue(delayRepayDetail, null)
                }
            })
    }

    fun getPayTarget() {
        subscribe(api().getPayChannel()) { setValue(payTarget, it) }
    }

    fun getPayUrlWeb(success: (ApiResponse<String>) -> Unit) {
        subscribe(api().getPayUrl(repayDetail.value?.oid)) { success(it) }
    }

    fun getDelayPayUrlWeb(success: (ApiResponse<String>) -> Unit) {
        subscribe(api().getDelayPayUrl(delayRepayDetail.value?.oid)) { success(it) }
    }

    /**
     * 上传凭证
     */
    val img = MutableLiveData<Uri>()
    val UTRString = MutableLiveData("")
    val imgs = MutableLiveData<MutableList<Uri>>()
    val img2 = MutableLiveData<Uri>()
    val img3 = MutableLiveData<Uri>()

    fun submit(success: (ApiResponse<String>) -> Unit) {
        if (UTRString.value.isNullOrBlank() || imgs.value.isNullOrEmpty()) {
            showToast(R.string.refund_utr_img_warn)
            return
        }

        if (imgs.value != null && imgs.value!!.size > 0) {
            imgs.value!!.forEach { imgUri ->
                val file = ContentHelper.uriToFileApiQ(imgUri, Application.instance)
                val hasAttachment = FileUtils.isFileExists(
                    ContentHelper.uriToFileApiQ(imgUri, Application.instance)
                )
//                subscribe(
//                    if (!hasAttachment)
//                        api().repayProof(oid, UTRString.value!!)
//                    else
//                        AppApi.uploadFile2ServerObservable(file).flatMap { api().repayProof(oid, UTRString.value!!, it.data) }
//                ) { success(it) }

                if (!hasAttachment)
                    showToast(R.string.refund_utr_img_warn)
                else
                    subscribe(
                        AppApi.uploadFile2ServerObservable(file)
                            .flatMap { api().repayProof(oid, UTRString.value!!, it.data) }
                    ) { success(it) }
            }
        } else {
//            subscribe(api().repayProof(oid, UTRString.value!!)) { success(it) }
            showToast(R.string.refund_utr_img_warn)
        }

    }

    fun postUtr() {
        api().repayProof(oid, UTRString.value!!)
    }

}
