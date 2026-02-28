package com.project.cashwallet.widget

import android.app.Activity
import com.project.cashwallet.R
import com.project.cashwallet.databinding.PopServiceBinding
import com.project.lib.util.AppUtil

class ServicePop(activity: Activity) : BasePopEx<PopServiceBinding>(activity, R.layout.pop_service) {

    var phoneNum: String? = null
    var whatApps: String? = null

    init {
        binding.tvCancel.setOnClickListener { dismiss() }
        binding.tvCopyPhone.setOnClickListener {
            AppUtil.copy2Clipboard(activity, phoneNum ?: "", activity.getString(R.string.tips_cope_success))
            dismiss()
        }
        binding.tvCopyMail.setOnClickListener {
            AppUtil.copy2Clipboard(activity, whatApps ?: "", activity.getString(R.string.tips_cope_success))
            dismiss()
        }
    }

    fun setupCopyContent(phoneNum: String, whatApps: String) = apply {
        this.phoneNum = phoneNum
        this.whatApps = whatApps
    }
}