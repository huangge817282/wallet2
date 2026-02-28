package com.project.cashwallet.ui.home.fg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import com.project.cashwallet.BR
import com.project.cashwallet.R
import com.project.cashwallet.databinding.FgBillBinding
import com.project.cashwallet.ui.bill.fg.BillListFg
import com.project.cashwallet.ui.bill.vm.BillListVM
import com.project.cashwallet.ui.home.vm.HomeVM
import com.project.lib.base.ui.mvvm.BaseMvvmFragment
import com.project.lib.util.ViewUtil
import com.project.lib.util.replaceFragment

class BillFragment : BaseMvvmFragment<FgBillBinding, BillListVM>() {


    override fun getLayoutId(): Int = R.layout.fg_bill

    override fun onActivityReady() {
    }

    override fun convertContent(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) {
    }

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<BillListVM> = BillListVM::class.java

    override fun onViewModelReady() {
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart,
                paddingTop + ViewUtil.getStatusBarHeight(requireActivity()),
                paddingEnd,
                paddingBottom
            )
        }
        replaceFragment(R.id.layFragment, BillListFg())

        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary)
        binding.refreshLayout.setOnRefreshListener { viewModel.loadData(true) }

        viewModel.update.observe(this) { binding.refreshLayout.isRefreshing = false }
    }
}