package com.project.purplewella.ui.home.fg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.project.lib.base.ui.mvvm.BaseMvvmFragment
import com.project.lib.util.ViewUtil
import com.project.lib.util.replaceFragment
import com.project.lib.widget.EmptyStatus
import com.project.purplewella.BR
import com.project.purplewella.R
import com.project.purplewella.app.Application
import com.project.purplewella.databinding.FgBillBinding
import com.project.purplewella.ui.bill.fg.BillListFg
import com.project.purplewella.ui.bill.vm.BillListVM
import org.json.JSONObject

class BillFragment : BaseMvvmFragment<FgBillBinding, BillListVM>() {


    override fun getLayoutId(): Int = R.layout.fg_bill

    override fun onActivityReady() {
    }

    override fun convertContent(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ) {
    }

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<BillListVM> = BillListVM::class.java

    override fun onViewModelReady() {
        viewModel.loadData(true)
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart,
                paddingTop,
                paddingEnd,
                paddingBottom
            )
        }

        viewModel.emptyStatus.observe(this) {
            if (it == EmptyStatus.STATUS_NO_DATA) {
                binding.llEmptyData.visibility = View.VISIBLE
                binding.layFragment.visibility = View.GONE
            } else {
                binding.llEmptyData.visibility = View.GONE
                binding.layFragment.visibility = View.VISIBLE
            }
        }

        replaceFragment(R.id.layFragment, BillListFg())

        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary)
        binding.refreshLayout.setOnRefreshListener { viewModel.loadData(true) }

        viewModel.update.observe(this) { binding.refreshLayout.isRefreshing = false }

        val props = JSONObject()
        props.put("Bill", "进入Bill页")
        props.put("登录账号", Application.instance.getUser())
        Application.instance.mp.track("Bill账单页", props)

    }

}