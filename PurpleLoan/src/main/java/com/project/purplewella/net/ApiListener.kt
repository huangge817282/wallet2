package com.project.purplewella.net

import com.project.lib.base.ui.IBaseTransition
import com.project.lib.constants.Constants.LoadingType
import com.project.lib.net.callback.NetworkCallback
import com.project.lib.net.exception.ApiException
import com.project.lib.util.ToastUtilsEx
import com.project.purplewella.R
import com.project.purplewella.app.Application
import io.reactivex.rxjava3.disposables.Disposable
import org.json.JSONObject


abstract class ApiListener<T> @JvmOverloads constructor(
    transition: IBaseTransition? = null, @LoadingType status: Int = LoadingType.DIALOG,
    var banToast: Boolean = false
) : NetworkCallback<T>(transition, status) {

    override fun onStart(disposable: Disposable) = showLoading()

    override fun onNetworkDisconnected() {
        cancelLoading()
        ToastUtilsEx.showShort(R.string.connect_error)
        onFailed()
    }

    override fun onResponse(bean: T) {
        cancelLoading()
        onSuccess(bean)
    }

    override fun onError(e: ApiException) {
        cancelLoading()
        ToastUtilsEx.showShort(e.msg)
        onFailed(e)

    }

    protected open fun shouldShowLoading(): Boolean {
        return transition != null && (status == LoadingType.DIALOG || status == LoadingType.LAYOUT)
    }

    protected open fun cancelLoading() {
        if (shouldShowLoading()) {
            if (status == LoadingType.LAYOUT) {
                transition.hideLoadingLayout()
            } else if (status == LoadingType.DIALOG) {
                transition.dismissLoadingDialog()
            }
        }
    }

    protected open fun showLoading() {
        if (shouldShowLoading()) {
            when (status) {
                LoadingType.LAYOUT -> transition.showLoadingLayout()
                LoadingType.DIALOG -> transition.showLoadingDialog()
            }
        }
    }

    abstract fun onSuccess(result: T)
    open fun onFailed(e: ApiException? = null) = Unit
}