package com.project.purplewella.ui.bill.fg

import com.chad.library.adapter.base.listener.OnItemClickListener
import com.project.purplewella.app.AppRouter
import com.project.purplewella.bean.OrderItem
import com.project.purplewella.bean.OrderList
import com.project.purplewella.event.AuthEvent
import com.project.purplewella.recycler.BaseNestRecyclerFragment
import com.project.purplewella.ui.bill.adapter.BillAdapter
import com.project.purplewella.ui.bill.vm.BillListVM
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

class BillListFg :
    BaseNestRecyclerFragment<OrderItem, OrderItem, OrderList, BillAdapter, BillListVM>() {

    override var initAtOnce: Boolean = false

    override fun isRegisterEventBus(): Boolean = true

    override fun initAdapter() = BillAdapter {
        AppRouter.refund(requireActivity(), it.oid)
    }

    override fun getViewModelClass(): Class<BillListVM> = BillListVM::class.java
    override fun itemClickListener(): OnItemClickListener = OnItemClickListener { _, _, _ -> }

    override fun onViewModelReady() {
        super.onViewModelReady()
        refreshLayout.setEnableRefresh(false)
//        adapter.addHeaderView(Space(requireActivity()).apply {
//            layoutParams = ViewGroup.LayoutParams(0, dp2px(9f))
//        })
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
}