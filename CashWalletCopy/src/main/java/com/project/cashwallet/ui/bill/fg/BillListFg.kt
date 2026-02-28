package com.project.cashwallet.ui.bill.fg

import android.view.ViewGroup
import android.widget.Space
import com.chad.library.adapter.base.listener.OnItemClickListener
import com.project.cashwallet.app.goBrowser
import com.project.cashwallet.bean.AuthEvent
import com.project.cashwallet.bean.OrderItem
import com.project.cashwallet.bean.OrderList
import com.project.cashwallet.recycler.BaseNestRecyclerFragment
import com.project.cashwallet.ui.bill.adapter.BillAdapter
import com.project.cashwallet.ui.bill.vm.BillListVM
import com.project.lib.util.dp2px
import com.scwang.smart.refresh.layout.api.RefreshFooter
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

class BillListFg : BaseNestRecyclerFragment<OrderItem, OrderItem, OrderList, BillAdapter, BillListVM>() {

    override var initAtOnce: Boolean = false

    override fun isRegisterEventBus(): Boolean = true

    override fun initAdapter() = BillAdapter { viewModel.getPayLing(it.oid) { link -> requireActivity().goBrowser(link) } }

    override fun getViewModelClass(): Class<BillListVM> = BillListVM::class.java
    override fun itemClickListener(): OnItemClickListener = OnItemClickListener { _, _, _ -> }

    override fun onViewModelReady() {
        super.onViewModelReady()
        refreshLayout.setEnableRefresh(false)
        adapter.addHeaderView(Space(requireActivity()).apply {
            layoutParams = ViewGroup.LayoutParams(0, dp2px(9f))
        })
    }

    override fun onResume() {
        super.onResume()
        if (viewModel.data.isEmpty()) viewModel.loadData(true)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onAuthChanged(event: AuthEvent) {
        if (!event.isLogin) {
            viewModel.data.clear()
            adapter.notifyDataSetChanged()
        }
    }

    override fun initFooter(): RefreshFooter? {
        return super.initFooter().apply {

        }
    }
}
