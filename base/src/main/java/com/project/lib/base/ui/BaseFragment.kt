package com.project.lib.base.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.IdRes
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import com.project.lib.widget.EmptyHolder
import com.project.lib.widget.EmptyLayout
import com.project.lib.widget.LoadingDialog
import me.jessyan.autosize.AutoSizeConfig
import me.jessyan.autosize.internal.CustomAdapt
import org.greenrobot.eventbus.EventBus

abstract class BaseFragment<DataBinding : ViewDataBinding> : Fragment(), UIHost, LifecycleObserver, BackPress, EmptyHolder.OnRetryListener {

    protected lateinit var binding: DataBinding
    override var loadingDialog: LoadingDialog? = null
    protected open var contentView: View? = null
    var emptyHolder: EmptyHolder? = null
        set(value) {
            field = value?.apply { retryListener = this@BaseFragment }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isRegisterEventBus()) EventBus.getDefault().register(this)
        requireActivity().lifecycle.addObserver(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        var customerRoot: ViewGroup? = null
        if (contentView == null) {
            customerRoot = initCusRoot()
            binding = DataBindingUtil.inflate(inflater, getLayoutId(), customerRoot ?: container, false)
            binding.lifecycleOwner = viewLifecycleOwner
            binding.executePendingBindings()
            contentView = customerRoot ?: binding.root
            onBindingReady()
        }
        try {
            convertContent(inflater, customerRoot ?: container, savedInstanceState)
            onContentReady()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return contentView
    }

    override fun onDestroyView() {
        super.onDestroyView()
        contentView = null
    }

    override fun onDestroy() {
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) EventBus.getDefault().unregister(this)
    }

    override fun onBackPress(): Boolean = false

    @LayoutRes
    protected abstract fun getLayoutId(): Int

    /**
     * fragment后续版本将废弃生命周期onActivityCreated, OnLifecycleEvent为监听宿主Activity生命周期的替代方案, 但其执行会先于onCreateView
     */
    @OnLifecycleEvent(Lifecycle.Event.ON_CREATE)
    protected abstract fun onActivityReady()

    protected abstract fun onBindingReady()

    protected abstract fun convertContent(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?)

    protected abstract fun onContentReady()

    protected open fun initCusRoot(): ViewGroup? = null

    override fun requireLoadingDialog(): LoadingDialog = loadingDialog ?: LoadingDialog(requireActivity()).apply { loadingDialog = this }
}