package com.project.purplewella.ui.bill.ac

import com.didi.drouter.annotation.Router
import com.project.purplewella.BR
import com.project.purplewella.R
import com.project.purplewella.databinding.AcBillListBinding
import com.project.purplewella.ui.bill.fg.BillListFg
import com.project.purplewella.ui.bill.vm.BillListVM
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.lib.util.ViewUtil

@Router(path = "/billList")
class BillListActivity : BaseMvvmActivity<AcBillListBinding, BillListVM>() {
    override fun getLayoutId(): Int = R.layout.ac_bill_list

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<BillListVM> = BillListVM::class.java

    override fun onBindingReady() {
        super.onBindingReady()
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart,
                paddingTop + ViewUtil.getStatusBarHeight(context),
                paddingEnd,
                paddingBottom
            )
        }
        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary)
        binding.refreshLayout.setOnRefreshListener { viewModel.loadData(true) }
    }

    override fun onViewModelReady() {
        viewModel.update.observe(this) { binding.refreshLayout.isRefreshing = false }
        replaceFragment(R.id.layFragment, BillListFg())
    }

    override fun isImmersionBarEnabled() = true
}