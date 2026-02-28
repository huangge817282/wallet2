package com.project.purplewella.recycler

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.listener.OnItemClickListener
import com.project.lib.widget.EmptyStatus
import com.project.purplewella.R
import com.project.purplewella.databinding.FragmentRecyclerBinding
import com.scwang.smart.refresh.layout.constant.RefreshState
import java.util.*
import kotlin.concurrent.schedule

abstract class BaseNestRecyclerFragment<ConvertItem, Item, Result : Any, Adapter : BaseQuickAdapter<ConvertItem, *>,
        VM : BaseNestRecyclerVM<ConvertItem, Item, Result>> : BaseRefreshableFragment<FragmentRecyclerBinding, VM>() {

    lateinit var adapter: Adapter
    lateinit var cusRoot: LinearLayout
    open var delayLoad: Long = 0L
    open var initAtOnce: Boolean = true

    override fun getVariableId(): Int = 0

    override fun getLayoutId(): Int = R.layout.fragment_recycler

    override fun loadData(type: Int) =
        viewModel.loadData(type == RefreshType.PULL_DOWN, success = { loadSuccess() }, failed = { loadFailed() })

    open fun loadSuccess() {
        binding.layEmpty.apply {
            setShowEmptyIcon(R.mipmap.ic_bill_no_data)
            setEmptyMessage(getString(R.string.you_donot_have_any_bills_yet))
            if (viewModel.data.isEmpty()) onNoData() else hide()
        }
    }

    open fun loadFailed() {
        refreshLayout.apply {
            when (state) {
                RefreshState.Refreshing -> finishRefresh(false)
                RefreshState.Loading -> finishLoadMore(false)
                else -> Unit
            }
        }
        binding.layEmpty.apply {
            setShowEmptyIcon(R.mipmap.ic_bill_no_data)
            setEmptyMessage(getString(R.string.you_donot_have_any_bills_yet))
            if (viewModel.data.isEmpty()) onNoData() else hide()
        }
    }

    override fun onActivityReady() {}

    override fun convertContent(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) {
        binding.recyclerview.layoutManager = initLayoutManager()
        adapter = initAdapter()
        binding.recyclerview.adapter = adapter

        adapter.apply {
            setOnItemClickListener(itemClickListener())
            setNewInstance(viewModel.data)
        }
    }

    override fun onViewModelReady() {
        super.onViewModelReady()
        viewModel.update.observe(this) {
            refreshLayout.apply {
                setEnableLoadMore(canLoadMore(it))
                when (state) {
                    RefreshState.Refreshing -> finishRefresh()
                    RefreshState.Loading -> finishLoadMore()
                    else -> Unit
                }
            }
            binding.recyclerview.adapter?.notifyDataSetChanged()
        }
        viewModel.forceLoad.observe(this) { refreshLayout.apply { if (it == RefreshType.PULL_DOWN) autoRefresh() else autoLoadMore() } }
        refreshLayout.setEnableLoadMore(viewModel.isPaging)
        if (initAtOnce) {
            if (delayLoad > 0) {
                Timer().schedule(delayLoad) {
                    loadData(RefreshType.PULL_DOWN)
                }
            } else {
                loadData(RefreshType.PULL_DOWN)
            }
        }

    }

    protected open fun canLoadMore(newArrivals: Int): Boolean = viewModel.isPaging && newArrivals > 0

    @JvmOverloads
    protected fun addFixedHead(view: View, index: Int = -1) {
        binding.layFixHead.addView(view, index)
        binding.layFixHead.visibility = View.VISIBLE
    }

    @JvmOverloads
    protected fun addFixedFooter(view: View, index: Int = -1) {
        cusRoot.addView(view, index)
    }

    override fun initCusRoot(): ViewGroup = LinearLayout(requireActivity()).apply {
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        orientation = LinearLayout.VERTICAL
        addView(refreshLayout, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        cusRoot = this
    }

    abstract fun initAdapter(): Adapter

    open fun initLayoutManager(): RecyclerView.LayoutManager = LinearLayoutManager(requireActivity())

    abstract fun itemClickListener(): OnItemClickListener
}