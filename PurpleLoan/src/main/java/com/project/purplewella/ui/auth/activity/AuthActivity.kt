package com.project.purplewella.ui.auth.activity

import android.graphics.Color
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import com.didi.drouter.annotation.Router
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.purplewella.BR
import com.project.purplewella.BuildConfig
import com.project.purplewella.R
import com.project.purplewella.app.Application
import com.project.purplewella.app.toast
import com.project.purplewella.databinding.AcLoginBinding
import com.project.purplewella.event.AuthEvent
import com.project.purplewella.ui.auth.vm.AuthVM
import org.greenrobot.eventbus.EventBus
import org.json.JSONObject


@Router(path = "/auth")
class AuthActivity : BaseMvvmActivity<AcLoginBinding, AuthVM>() {
    override fun getLayoutId(): Int = R.layout.ac_login

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<AuthVM> = AuthVM::class.java

    override fun onBindingReady() {
        super.onBindingReady()
//        adjustPaddingStatusBar(binding.root)
        val part1 = getString(R.string.login_agreement_1)
        val part2 = getString(R.string.login_agreement_2)
        val part3 = getString(R.string.login_agreement_3)
        val part4 = getString(R.string.login_agreement_4)
        val part5 = getString(R.string.login_agreement_5)
        val spannableStringBuilder = SpannableStringBuilder()
        // 添加 part1 并设置颜色
        val part1Span = SpannableStringBuilder(part1)
        part1Span.setSpan(
            ForegroundColorSpan(getColor(R.color.color_login_warn_gray)),
            0,
            part1.length,
            SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableStringBuilder.append(part1Span)
        // 添加 part2 并设置颜色
        val part2Span = SpannableStringBuilder(part2)
        part2Span.setSpan(
            ForegroundColorSpan(getColor(R.color.textPrimary)),
            0,
            part2.length,
            SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableStringBuilder.append(part2Span)
        // 添加 part3 并设置颜色
        val part3Span = SpannableStringBuilder(part3)
        part3Span.setSpan(
            ForegroundColorSpan(getColor(R.color.color_login_warn_gray)),
            0,
            part3.length,
            SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableStringBuilder.append(part3Span)
        // 添加 part4 并设置颜色
        val part4Span = SpannableStringBuilder(part4)
        part4Span.setSpan(
            ForegroundColorSpan(getColor(R.color.textPrimary)),
            0,
            part4.length,
            SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableStringBuilder.append(part4Span)
        // 添加 part5 并设置颜色
        val part5Span = SpannableStringBuilder(part5)
        part5Span.setSpan(
            ForegroundColorSpan(getColor(R.color.color_login_warn_gray)),
            0,
            part5.length,
            SpannableStringBuilder.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableStringBuilder.append(part5Span)
        binding.tvContent.text = spannableStringBuilder

        val hint = getString(R.string.please_enter_phone_number)
        val spannableString = SpannableString(hint) // 设置 hint 字体大小
        spannableString.setSpan(
            RelativeSizeSpan(0.75f),
            0,
            hint.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        binding.etTelephone.hint = spannableString

        val hintCode = getString(R.string.enter_your_code)
        val spannableCode = SpannableString(hintCode) // 设置 hint 字体大小
        spannableCode.setSpan(
            RelativeSizeSpan(0.75f),
            0,
            hintCode.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        binding.etCode.hint = spannableCode
    }

    override fun onViewModelReady() {
        viewModel.isAgree.observe(this) { binding.ivAgree.isSelected = it }

        binding.tvCode.text = BuildConfig.PHONECODE
        binding.tvLogin.setOnClickListener {
            viewModel.login {
                EventBus.getDefault().post(AuthEvent(true))
                if(it.status==404&&it.message=="Incorrect username or password"){
                    toast("Incorrect username or password")
                }else{
                    toast(it.message ?: "", onDismiss = { finish() })
                }

            }
        }
    }

    override fun isImmersionBarEnabled() = true
}