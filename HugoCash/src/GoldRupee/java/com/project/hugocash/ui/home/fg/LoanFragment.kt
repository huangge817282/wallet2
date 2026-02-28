package com.project.hugocash.ui.home.fg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.MarginLayoutParams
import com.project.hugocash.BR
import com.project.hugocash.R
import com.project.hugocash.app.*
import com.project.hugocash.bean.Status
import com.project.hugocash.databinding.FgLoanBinding
import com.project.hugocash.ui.home.vm.HomeVM
import com.project.lib.base.ui.mvvm.BaseMvvmFragment
import com.project.lib.util.ViewUtil
import com.project.lib.util.dp2px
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
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart, paddingTop + ViewUtil.getStatusBarHeight(requireActivity()), paddingEnd, paddingBottom
            )
        }

        binding.tvApply.setOnClickListener { if (isLogin()) viewModel.loan() else AppRouter.auth(it.context) }
        binding.tvViewDetails.setOnClickListener { AppRouter.billConfirm(it.context, viewModel.currentOrder.value ?: return@setOnClickListener) }
        binding.tvRepayment.setOnClickListener {
            requireActivity().goFullRepay(viewModel.currentOrder.value?.bill?.oid ?: return@setOnClickListener)
        }
        binding.ivAds.roundRect(24f)
    }

    override fun onViewModelReady() {
        viewModel.currentOrder.observe(this) {
            binding.refreshLayout.isRefreshing = false

            val quota = (it?.quota?.toBigDecimal() ?: BigDecimal(50000)).formatAmountWithSymbol()
            binding.tvQuota.text = quota
            binding.tvQuota2.text = quota

            binding.tvRepayment.setBackgroundResource(if (it?.status == Status.EXCEED) R.drawable.btn_repayment_failed else R.drawable.bg_btn)
            binding.ivRepayment.visibility = if (it?.status == Status.EXCEED) View.GONE else View.VISIBLE
            (binding.tvRepaymentLabel.layoutParams as MarginLayoutParams).topMargin = dp2px(if (it?.status == Status.EXCEED) 51f else 7f)
//            binding.tvRepayment.setTextColor(getColor(if (it?.status == Status.EXCEED) R.color.white else R.color.colorPrimary))

            val appliable = it == null || it.status == Status.APPLYING || it.status == Status.VISITOR || it.status == Status.PAID || it.status == Status.NONE

            binding.layAppliable.visibility = if (appliable) View.VISIBLE else View.GONE
            binding.layApplied.visibility = if (!appliable) View.VISIBLE else View.GONE

            binding.layIntro.visibility = if (it?.status == Status.APPLYING) View.GONE else View.VISIBLE
            binding.layApplying.visibility = if (isLogin() && it?.status == Status.APPLYING) View.VISIBLE else View.GONE

            binding.tvRepayAmount.text = it?.repay_money.formatAmount()

            binding.tvCycle.text = "${it?.default_loan_time} days"
            binding.tvInterest.text = "${((it?.default_loan_interest?.toBigDecimal() ?: BigDecimal.ZERO) * BigDecimal(100)).stripTrailingZeros()}% /day"
            binding.tvQuotaLabel.text = "Loan amount ($FIAT_SYMBOL)"
            binding.tvQuotaLabel2.text = "${getString(R.string.loan_amount)} ($FIAT_SYMBOL)"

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