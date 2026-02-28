package com.project.hugocash.ui.home.fg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import com.project.hugocash.BR
import com.project.hugocash.R
import com.project.hugocash.app.serverStamp2Date
import com.project.hugocash.databinding.FgBillBinding
import com.project.hugocash.ui.bill.fg.BillListFg
import com.project.hugocash.ui.bill.vm.BillListVM
import com.project.hugocash.ui.home.vm.HomeVM
import com.project.lib.base.ui.mvvm.BaseMvvmFragment
import com.project.lib.util.ViewUtil
import com.project.lib.util.replaceFragment

class BillFragment : BaseMvvmFragment<FgBillBinding, HomeVM>() {


    override fun getLayoutId(): Int = R.layout.fg_bill

    override fun onActivityReady() {
    }

    override fun convertContent(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) {
    }

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<HomeVM> = HomeVM::class.java

    override fun onViewModelReady() {
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart,
                paddingTop + ViewUtil.getStatusBarHeight(requireActivity()),
                paddingEnd,
                paddingBottom
            )
        }
//        replaceFragment(R.id.layFragment, BillListFg())

        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary)
        binding.refreshLayout.setOnRefreshListener { viewModel.currentOrder(false) }

        viewModel.currentOrder.observe(this) {
            binding.refreshLayout.isRefreshing = false
            binding.tvDate.text = it?.bill?.repayment_time.serverStamp2Date()
            binding.tvRefund.text = it?.repay_money.toString()
            binding.tvOver.text = it?.bill?.delay_day
        }
    }
}