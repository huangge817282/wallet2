package com.project.lib.base.ui.mvvm

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.annotation.CallSuper
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import com.project.lib.base.ui.BaseActivity
import com.project.lib.base.ui.mvvm.factory.BundleFactory
import com.project.lib.base.ui.mvvm.viewmodel.BaseViewModel

abstract class BaseMvvmActivity<DataBinding : ViewDataBinding, VM : BaseViewModel> : BaseActivity<DataBinding>(), VMHost<VM> {
    lateinit var viewModel: VM

    @CallSuper
    override fun onBindingReady() {
        viewModel = ViewModelProvider(this)[getViewModelClass()]
        binding.setVariable(getVariableId(), viewModel);
    }

    @CallSuper
    override fun onContentReady() {
        lifecycle.addObserver(viewModel.lifecycleObserver)
        ObserveHelper.commonBind(viewModel, this, emptyHolder) { requireLoadingDialog() }
        onViewModelReady()
    }

    override fun onRetry() {
        viewModel.onRetry()
    }


    override fun <T> updateValue(liveData: MutableLiveData<T>, value: T?) {
        viewModel.setValue(liveData, value)
    }

    override fun initContent(savedInstanceState: Bundle?) {}

    protected abstract fun getVariableId(): Int

    protected fun goWeb(url:String){

        val packageManager = packageManager
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        val activities = packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        val isIntentSafe = activities.isNotEmpty()
        if (isIntentSafe) {
            startActivityForResult(intent, 100)
        } else {
            // 没有安装浏览器
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100) {
            if (resultCode == RESULT_OK) {
                // 浏览器打开成功
            } else {
                // 浏览器打开失败


            }
        }
    }

}