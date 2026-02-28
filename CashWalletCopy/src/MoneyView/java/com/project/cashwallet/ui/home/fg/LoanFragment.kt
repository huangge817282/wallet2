package com.project.cashwallet.ui.home.fg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.project.cashwallet.BR
import com.project.cashwallet.R
import com.project.cashwallet.app.*
import com.project.cashwallet.bean.Status
import com.project.cashwallet.databinding.FgLoanBinding
import com.project.cashwallet.ui.home.vm.HomeVM
import com.project.lib.base.ui.mvvm.BaseMvvmFragment
import com.project.lib.util.ViewUtil
import com.project.lib.util.getColor
import java.math.BigDecimal

class LoanFragment : BaseMvvmFragment<FgLoanBinding, HomeVM>() {
    override fun getLayoutId(): Int = R.layout.fg_loan

    override fun onActivityReady() {
    }

    override fun convertContent(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) {
    }

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<HomeVM> = HomeVM::class.java

    override fun onBindingReady() {
        super.onBindingReady()
        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary)
        binding.refreshLayout.isEnabled = false
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart, paddingTop + ViewUtil.getStatusBarHeight(requireActivity()), paddingEnd, paddingBottom
            )
        }

        binding.itemAmount.label.setText(R.string.loan_amount)
        binding.itemDateApply.label.setText(R.string.label_item_application_date)
        binding.itemDateRefund.label.setText(R.string.label_item_refund_date)
        binding.itemCommission.label.setText(R.string.label_item_commission)
        binding.itemFee.label.setText(R.string.label_item_service_fee)
        binding.itemInterests.label.setText(R.string.label_item_interests)

        binding.tvApply.setOnClickListener { if (isLogin()) viewModel.loan() else AppRouter.auth(it.context) }
        binding.tvViewDetails.setOnClickListener { AppRouter.billConfirm(it.context, viewModel.currentOrder.value ?: return@setOnClickListener) }
        binding.tvRepayment.setOnClickListener {
            requireActivity().goFullRepay(viewModel.currentOrder.value?.bill?.oid ?: return@setOnClickListener)
//            viewModel.getPayLing { link -> requireActivity().goBrowser(link) }
        }

    }

    override fun onViewModelReady() {
        viewModel.currentOrder.observe(this) {
            binding.refreshLayout.isRefreshing = false
            binding.refreshLayout.isEnabled = it?.bill != null


            val quota = (it?.quota?.toBigDecimal() ?: BigDecimal(50000)).formatAmountWithSymbol()
            binding.tvQuota.text = quota
            binding.tvQuota2.text = quota

            binding.tvDateRepayLabel.setTextColor(getColor(if (it?.isExceed() == true) R.color.textWarning else R.color.textLabelPrimary2))
            binding.tvDateRepay.setTextColor(getColor(if (it?.isExceed() == true) R.color.textWarning else R.color.textLabelPrimary))
            binding.tvRepayment.setBackgroundResource(if (it?.isExceed() == true) R.drawable.btn_repayment_failed else R.drawable.btn_primary_deep_r21)

            val appliable = it == null || it.status == Status.APPLYING || it.status == Status.VISITOR || it.status == Status.PAID || it.status == Status.NONE
            binding.layAppliable.visibility = if (appliable) View.VISIBLE else View.GONE
            binding.layApplied.visibility = if (!appliable) View.VISIBLE else View.GONE

            binding.layIntro.visibility = if (it?.status == Status.APPLYING) View.GONE else View.VISIBLE
            binding.layApplying.visibility = if (isLogin() && it?.status == Status.APPLYING) View.VISIBLE else View.GONE

//            binding.layContent.setBackgroundResource(
//                if (binding.layAppliable.visibility == View.VISIBLE && binding.layApplying.visibility == View.VISIBLE) R.mipmap.bg2
//                else R.mipmap.bg1
//            )
//            binding.layAds.visibility = binding.layAppliable.visibility

            binding.tvRepayAmount.text = it?.repay_money.formatAmountWithSymbol()
            binding.tvDateRepay.text = it?.repayment_time.serverDate2Date()

            binding.itemAmount.content.text = it?.money.formatAmountWithSymbol()
            binding.itemDateApply.content.text = it?.bill?.add_time.serverStamp2Date()
            binding.itemDateRefund.content.text = it?.bill?.repayment_time.serverStamp2Date()
            binding.itemCommission.content.text = it?.commission.formatAmountWithSymbol()
            binding.itemFee.content.text = it?.bill?.repay_interest
            binding.itemInterests.content.text = it?.serviceFee.formatAmountWithSymbol()

        }

        binding.refreshLayout.setOnRefreshListener { viewModel.currentOrder(false) }

    }

    override fun onResume() {
        super.onResume()
        viewModel.currentOrder()
    }

//    override fun isRegisterEventBus() = true
//
//    @Subscribe(threadMode = ThreadMode.MAIN)
//    fun onAuthChanged(event: AuthEvent) {
//        if (!event.isLogin) {
//            binding.layIntro.visibility = View.VISIBLE
//            binding.layApplying.visibility = View.GONE
//        }
//    }
}