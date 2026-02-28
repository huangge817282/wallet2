package com.project.cashwallet.ui.me.vm

import android.net.Uri
import androidx.lifecycle.MutableLiveData
import com.blankj.utilcode.util.FileUtils
import com.project.cashwallet.R
import com.project.cashwallet.app.Application
import com.project.cashwallet.app.api
import com.project.cashwallet.app.subscribe
import com.project.cashwallet.bean.ApiResponse
import com.project.cashwallet.net.AppApi
import com.project.lib.base.ui.mvvm.viewmodel.BaseViewModel
import com.project.lib.util.ContentHelper

class FeedbackVM : BaseViewModel() {

    val content = MutableLiveData("")
    val contactDetail = MutableLiveData("")
    val img = MutableLiveData<Uri>()

    fun submit(success: (ApiResponse<String>) -> Unit) {
        if (content.value.isNullOrBlank() || contactDetail.value.isNullOrBlank()) {
            showToast(R.string.tips_input_feedback)
            return
        }
        val file = ContentHelper.uriToFileApiQ(img.value, Application.instance)
        val hasAttachment = FileUtils.isFileExists(ContentHelper.uriToFileApiQ(img.value, Application.instance))
        subscribe(
            if (!hasAttachment)
                api().feedback(content.value!!, contactDetail.value!!)
            else
                AppApi.uploadFile2ServerObservable(file).flatMap { api().feedback(content.value!!, contactDetail.value!!, it.data) }
        ) { success(it) }
    }

}