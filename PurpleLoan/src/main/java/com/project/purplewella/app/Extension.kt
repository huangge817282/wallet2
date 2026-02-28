package com.project.purplewella.app

import android.app.Activity
import android.content.Intent
import android.graphics.Outline
import android.net.Uri
import android.text.TextPaint
import android.text.TextUtils
import android.text.style.ClickableSpan
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import androidx.annotation.ColorInt
import androidx.fragment.app.FragmentActivity
import com.hjq.xtoast.XToast
import com.permissionx.guolindev.PermissionX
import com.project.lib.base.ui.IBaseTransition
import com.project.lib.base.ui.mvvm.viewmodel.BaseViewModel
import com.project.lib.helper.ActivityHelper
import com.project.lib.rx.RxHelper
import com.project.lib.util.DateUtil
import com.project.lib.util.DensityUtil
import com.project.lib.util.LocaleUtil
import com.project.lib.util.SPUtils
import com.project.lib.util.StringUtil
import com.project.purplewella.BuildConfig
import com.project.purplewella.R
import com.project.purplewella.net.ApiListener
import com.project.purplewella.net.AppApi
import com.project.purplewella.net.AppNetwork
import io.reactivex.rxjava3.core.Observable
import okhttp3.HttpUrl.Companion.toHttpUrl
import java.text.SimpleDateFormat

fun intent(action: String): Intent = ActivityHelper.getIntent(action)

fun api(): AppApi = AppNetwork.getApi(AppApi::class.java)

fun View.roundRect(size: Float) {
    outlineProvider = object : ViewOutlineProvider() {
        override fun getOutline(p0: View?, outline: Outline?) {
            outline?.setRoundRect(
                0,
                0,
                width,
                height,
                DensityUtil.dp2px(context.resources, size).toFloat()
            )
        }
    }
    clipToOutline = true
}

class SimpleClickSpan(
    @ColorInt var color: Int,
    var click: (v: View) -> Unit,
    var underLine: Boolean = false
) : ClickableSpan() {
    override fun onClick(widget: View) {
        click(widget)
    }

    override fun updateDrawState(ds: TextPaint) {
        super.updateDrawState(ds)
        ds.color = color
        ds.isAntiAlias = true;
        ds.isUnderlineText = underLine
    }
}

fun FragmentActivity.requestPermission(permission: String, success: () -> Unit = {}) {
    requestPermission(listOf(permission), success)
}

fun FragmentActivity.requestPermission(permissions: List<String>, success: () -> Unit = {}) {
    PermissionX.init(this)
        .permissions(permissions)
        .request { allGranted: Boolean, _: List<String?>?, _: List<String?>? -> if (allGranted) success() }
}

fun Activity.toast(
    content: String,
    outsideTouchable: Boolean = false,
    duration: Int = 1000,
    onShow: (toast: XToast<*>?) -> Unit = {},
    onDismiss: (toast: XToast<*>?) -> Unit = {},
) = XToast<XToast<*>>(this).apply {
    setContentView(R.layout.layout_toast)
    setGravity(Gravity.CENTER)
    // 设置显示时长
    setDuration(duration)
    // 设置外层是否能被触摸
    setOutsideTouchable(outsideTouchable)
    setText(R.id.tv, content)
    setOnToastLifecycle(object : XToast.OnLifecycle {
        override fun onShow(toast: XToast<*>?) = onShow(toast)

        override fun onDismiss(toast: XToast<*>?) = onDismiss(toast)

    })
}.show()

fun Activity.goBrowser(url: String?) {
    if(!TextUtils.isEmpty(url)){
        startActivity(Intent(Intent.ACTION_VIEW).setData(Uri.parse(url)))
    }
}

fun Activity.goFullRepay(oid: String) {
    goBrowser("${BuildConfig.DOMAIN}Repay/fullRepay/oid/${oid}.shtml")
}

//fun Activity.goRepayment(oid: String) {
//    goBrowser("${BuildConfig.DOMAIN}Repay/payUrl?oid=${oid}")
//}

fun <T : Any> BaseViewModel.subscribe(
    observable: Observable<T>,
    transition: IBaseTransition? = this,
    success: (T) -> Unit,
) {
    RxHelper.subscribe(observable, lifecycleObserver.owner, object : ApiListener<T>(transition) {
        override fun onSuccess(result: T) = success(result)
    })
}

/**
 * Subscribe with custom ApiListener for advanced error handling
 */
fun <T : Any> BaseViewModel.subscribe(
    observable: Observable<T>,
    listener: ApiListener<T>
) {
    RxHelper.subscribe(observable, lifecycleObserver.owner, listener)
}

fun Number?.formatAmount(): String = amountFormatter.format(this ?: 0)
fun Number?.formatAmountWithSymbol(): String = LocaleUtil.currencySym(SPUtils.getInstance(Application.instance).getString(ConstantKey.CURRENCY_SYMBOL,"$")) + amountFormatter.format(this ?: 0)
fun Any?.serverStamp2Date(): String =
    if (this == null) "" else DateUtil.format(DateUtil.FORMAT_DATE, StringUtil.toLong(this) * 1000L)
        ?: ""

fun String?.serverDate2Date(): String = if (this == null) "" else DateUtil.format(
    DateUtil.FORMAT_DATE,
    DateUtil.parse(DateUtil.FORMAT_SERVER_DATE, this)
) ?: ""

fun String?.data2YmdDate():String = if (this == null) "" else { SimpleDateFormat("dd-MM-yyyy").format(SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(this))}

fun String?.str2Percent(): String = if (this == null) "" else {
    "${(this.toDouble() * 100).toInt()}%"
}

//fun isLogin(): Boolean = false
fun isLogin(): Boolean =
    Application.instance.okHttpClient.cookieJar.loadForRequest(BuildConfig.DOMAIN.toHttpUrl()).let {
        if (it.isEmpty()) false else !(!it[0].name.equals(
            "PHPSESSID",
            ignoreCase = true
        ) || it[0].value.isEmpty())
    }

