package com.project.purplewella.recycler

import android.view.View
import android.view.ViewGroup
import androidx.annotation.IntDef
import androidx.databinding.ViewDataBinding
import com.project.lib.base.ui.mvvm.BaseMvvmFragment
import com.project.lib.base.ui.mvvm.viewmodel.BaseViewModel
import com.scwang.smart.refresh.footer.ClassicsFooter
import com.scwang.smart.refresh.header.ClassicsHeader
import com.scwang.smart.refresh.layout.SmartRefreshLayout
import com.scwang.smart.refresh.layout.api.RefreshFooter
import com.scwang.smart.refresh.layout.api.RefreshHeader

abstract class BaseRefreshableFragment<DataBinding : ViewDataBinding, VM : BaseViewModel> : BaseMvvmFragment<DataBinding, VM>() {
    protected open val refreshLayout: SmartRefreshLayout by lazy { SmartRefreshLayout(requireActivity()) }
    override fun onBindingReady() {
        super.onBindingReady()
        if (refreshLayout.layoutParams == null)
            refreshLayout.layoutParams = ViewGroup.MarginLayoutParams(
                ViewGroup.MarginLayoutParams.MATCH_PARENT,
                ViewGroup.MarginLayoutParams.MATCH_PARENT
            )
        val header = initHeader()
        if (header != null) refreshLayout.setRefreshHeader(header)
        val footer = initFooter()
        if (footer != null) refreshLayout.setRefreshFooter(footer)
        val content = initRefreshableContent()
        if (content != null) refreshLayout.setRefreshContent(content)
        refreshLayout.setOnRefreshListener {
            loadData(RefreshType.PULL_DOWN)
        }
        refreshLayout.setOnLoadMoreListener {
            loadData(RefreshType.PULL_UP)
        }
//        refreshLayout.setEnableOverScrollDrag(true)
    }

    override fun onViewModelReady() {}
    override fun initCusRoot(): ViewGroup = refreshLayout

    protected open fun initHeader(): RefreshHeader? = ClassicsHeader(requireActivity())
    protected open fun initFooter(): RefreshFooter? = ClassicsFooter(requireActivity())
    protected open fun initRefreshableContent(): View? = binding.root

    protected abstract fun loadData(@RefreshType type: Int)


    @kotlin.annotation.Retention(AnnotationRetention.SOURCE)
    @IntDef(RefreshType.PULL_DOWN, RefreshType.PULL_UP)
    annotation class RefreshType {
        companion object {
            const val PULL_DOWN = 0x001
            const val PULL_UP = 0x002
        }
    }
}