package com.project.lib.widget

import androidx.annotation.DrawableRes


interface EmptyHolder {


    @EmptyStatus
    var status: Int
    var retryListener: OnRetryListener?

    fun statusChange(@EmptyStatus status: Int) {
        when (status) {
            EmptyStatus.STATUS_HIDE -> onHide()
            EmptyStatus.STATUS_LOADING -> onLoading()
            EmptyStatus.STATUS_NO_NET -> onNoNetwork()
            EmptyStatus.STATUS_NO_DATA -> onNoData()
            EmptyStatus.STATUS_REQUEST_FAILED -> onFailed()
            EmptyStatus.STATUS_NO_DY_DATA -> onDeveloping()
        }
    }

    fun onHide()
    fun onLoading()
    fun onNoNetwork()
    fun onNoData()
    fun onFailed()
    fun onDeveloping()

    fun setEmptyMessage(msg: String?)
    fun setShowEmptyIcon(@DrawableRes resId: Int) = Unit

    /**
     * 点击重试监听器
     */
    interface OnRetryListener {
        fun onRetry() = Unit
    }
}

@kotlin.annotation.Retention(AnnotationRetention.SOURCE)
annotation class EmptyStatus {
    companion object {
        const val STATUS_HIDE = 0
        const val STATUS_LOADING = 1
        const val STATUS_NO_NET = 2
        const val STATUS_NO_DATA = 3
        const val STATUS_REQUEST_FAILED = 4
        const val STATUS_NO_DY_DATA = 5
    }
}