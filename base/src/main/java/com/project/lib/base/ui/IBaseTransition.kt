package com.project.lib.base.ui

import androidx.annotation.StringRes

interface IBaseTransition {
    /**
     * 显示加载动画
     */
    fun showLoadingLayout()

    /**
     * 隐藏加载
     */
    fun hideLoadingLayout()

    /**
     * 显示网络错误，modify 对网络异常在 BaseActivity 和 BaseFragment 统一处理
     */
    fun showNetError()

    /**
     * 显示没有数据
     */
    fun showNotData(@StringRes strId: Int)

    /**
     * 加载进度弹窗
     */
    fun showLoadingDialog()

    /**
     * 消除进度弹窗
     */
    fun dismissLoadingDialog()

    /**
     * 服务器请求失败，点击重试
     */
    fun showRequestFailed()
    fun showFunctionDeveloping()
}