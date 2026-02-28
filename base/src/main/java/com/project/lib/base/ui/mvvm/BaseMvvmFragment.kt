package com.project.lib.base.ui.mvvm

import android.content.Intent
import android.net.Uri
import androidx.annotation.CallSuper
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import com.project.lib.base.ui.BaseFragment
import com.project.lib.base.ui.mvvm.ObserveHelper.commonBindFragment
import com.project.lib.base.ui.mvvm.factory.BundleFactory
import com.project.lib.base.ui.mvvm.viewmodel.BaseViewModel
import com.project.lib.util.genVM

abstract class BaseMvvmFragment<DataBinding : ViewDataBinding, VM : BaseViewModel> : BaseFragment<DataBinding>(), VMHost<VM> {

    lateinit var viewModel: VM

    @CallSuper
    override fun onBindingReady() {
        viewModel = genVM(getViewModelClass(), requiredAcViewModel())
        if (!requiredAcViewModel()) {
            lifecycle.addObserver(viewModel.lifecycleObserver)
        }
        if (getVariableId() != 0) {
            binding.setVariable(getVariableId(), viewModel)
        }
    }

    override fun onContentReady() {
        commonBindFragment()
        onViewModelReady()
    }

//    override fun getDefaultViewModelProviderFactory(): ViewModelProvider.Factory = BundleFactory(arguments)
    override val defaultViewModelProviderFactory: ViewModelProvider.Factory
        get() = BundleFactory(arguments)
    override fun <T> updateValue(liveData: MutableLiveData<T>, value: T?) = viewModel.setValue(liveData, value)
    override fun onRetry() = viewModel.onRetry()

    protected abstract fun getVariableId(): Int
    open fun requiredAcViewModel(): Boolean = true
    fun <ACViewModel : BaseViewModel> acViewModel(clazz: Class<ACViewModel>) = ViewModelProvider(requireActivity())[clazz]

    fun goBowser(url:String?){
        val intent = Intent(Intent.ACTION_VIEW)
        intent.data = Uri.parse(url)
        startActivity(intent)
    }
}