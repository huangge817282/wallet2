package com.project.lib.base.ui.mvvm

import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.MutableLiveData
import com.project.lib.base.ui.mvvm.viewmodel.BaseViewModel

interface VMHost<VM : BaseViewModel> : HasDefaultViewModelProviderFactory {
    fun getViewModelClass(): Class<VM>

    /**
     * 在这里面写ViewModel与View的通信
     */
    fun onViewModelReady()

    fun <T> updateValue(liveData: MutableLiveData<T>, value: T?)
}