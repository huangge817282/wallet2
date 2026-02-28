package com.project.purplewella.ui.home.fg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.project.lib.base.ui.mvvm.BaseMvvmFragment
import com.project.lib.util.ToastUtilsEx
import com.project.lib.util.ViewUtil
import com.project.lib.util.getColor
import com.project.purplewella.BR
import com.project.purplewella.R
import com.project.purplewella.app.AppRouter
import com.project.purplewella.app.Application
import com.project.purplewella.app.formatAmountWithSymbol
import com.project.purplewella.app.isLogin
import com.project.purplewella.app.serverStamp2Date
import com.project.purplewella.bean.Status
import com.project.purplewella.databinding.FgLoanBinding
import com.project.purplewella.ui.home.vm.HomeVM
import org.json.JSONObject

class LoanFragment : BaseMvvmFragment<FgLoanBinding, HomeVM>() {
    override fun getLayoutId(): Int = R.layout.fg_loan

    override fun onActivityReady() {
    }

    override fun convertContent(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ) {
    }

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<HomeVM> = HomeVM::class.java

    override fun onBindingReady() {
        super.onBindingReady()

        val props = JSONObject()
        props.put("Loan", "首页-拉单")
        props.put("登录账号", Application.instance.getUser())
        Application.instance.mp.track("首页", props)

        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary)
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart,
                paddingTop + ViewUtil.getStatusBarHeight(requireActivity()),
                paddingEnd,
                paddingBottom
            )
        }

        binding.itemAmount.label.setText(R.string.label_item_amount_loan)
        binding.itemDateApply.label.setText(R.string.label_item_refund_date)
        binding.itemCommission.label.setText(R.string.label_item_commission)
        binding.itemFee.label.setText(R.string.label_item_service_fee)

        binding.adStep.setOnClickListener { if (isLogin()) viewModel.loan() else AppRouter.auth(it.context) }
        binding.tvApply.setOnClickListener {

            val props2 = JSONObject()
            props2.put("Apply", "申请贷款")
            props2.put("登录账号", Application.instance.getUser())
            Application.instance.mp.track("首页", props2)

            if (isLogin()) {
                if (viewModel.currentOrder.value?.status == 6) {
                    ToastUtilsEx.showShort(R.string.error_refused)
                }
                viewModel.loan()
            } else {
                AppRouter.auth(it.context)
            }
        }
        binding.tvViewDetails.setOnClickListener {

            val props3 = JSONObject()
            props3.put("Details", "查看贷款详情")
            props3.put("登录账号", Application.instance.getUser())
            Application.instance.mp.track("首页", props3)

            AppRouter.billConfirm(
                it.context,
                viewModel.currentOrder.value ?: return@setOnClickListener
            )
        }

        binding.tvRepayment.setOnClickListener {

            val props3 = JSONObject()
            props3.put("repayment", "点击还款")
            props3.put("登录账号", Application.instance.getUser())
            Application.instance.mp.track("首页", props3)

            AppRouter.refund(
                requireContext(),
                viewModel.currentOrder.value?.bill?.oid ?: return@setOnClickListener
            )
        }

    }

    override fun onViewModelReady() {
        viewModel.currentOrder.observe(this) { it ->
            binding.refreshLayout.isRefreshing = false

            val expectedLoanAmount = Application.instance.getLoanAmount()
            val quota = (it?.quota?.toBigDecimal()
                ?: expectedLoanAmount?.toBigDecimal()).formatAmountWithSymbol()
            binding.tvQuota.text = quota
            binding.tvQuota2.text = quota

            binding.tvRepayment.setBackgroundResource(if (it?.status == Status.EXCEED) R.drawable.btn_repayment_failed else R.drawable.bg_btn)

            binding.tvRepaymentExpiredWarn.apply {
                this.text =
                    if (it?.status == Status.EXCEED) getString(R.string.load_repayment_expired_warn) else getString(
                        R.string.load_repayment_excepted
                    )
                this.setTextColor(
                    if (it?.status == Status.EXCEED) getColor(R.color.text_expired_name) else getColor(
                        R.color.black
                    )
                )
            }

            binding.rlRepaymentExpired.setBackgroundResource(if (it?.status == Status.EXCEED) R.drawable.loan_repayment_expired_bg else R.drawable.loan_repayment_noexpired_bg)
            binding.tvDateRepayment.setTextColor(
                if (it?.status == Status.EXCEED) getColor(R.color.text_expired_name) else getColor(
                    R.color.color_text_ad
                )
            )
            binding.tvRepayAmount.setTextColor(
                if (it?.status == Status.EXCEED) getColor(R.color.text_expired_name) else getColor(
                    R.color.textPrimary
                )
            )
            binding.tvDateRepay.setTextColor(
                if (it?.status == Status.EXCEED) getColor(R.color.text_expired_name) else getColor(
                    R.color.color_0c1f79
                )
            )
//            (binding.tvRepaymentLabel.layoutParams as MarginLayoutParams).topMargin = dp2px(if (it?.status == Status.EXCEED) 51f else 7f)
//            binding.tvRepayment.setTextColor(getColor(if (it?.status == Status.EXCEED) R.color.white else R.color.colorPrimary))

            val appliable =
                it == null || it.status == Status.APPLYING || it.status == Status.VISITOR || it.status == Status.PAID || it.status == Status.NONE || it.status == Status.REFUSED

            binding.layAppliable.visibility = if (appliable) View.VISIBLE else View.GONE
            binding.layApplied.visibility = if (!appliable) View.VISIBLE else View.GONE

            binding.layIntro.visibility =
                if (it?.status == Status.APPLYING) View.GONE else View.VISIBLE
            binding.layApplying.visibility =
                if (isLogin() && it?.status == Status.APPLYING) View.VISIBLE else View.GONE

//            binding.tvRepayAmount.text = it?.repay_money?.toBigDecimal().formatAmountWithSymbol()

//            binding.tvRepayAmount.text = it?.repay_money?.toBigDecimal().formatAmountWithSymbol()
            it?.repay_money?.takeIf { it.isNotEmpty() }?.let {
                binding.tvRepayAmount.text = it.toBigDecimal().formatAmountWithSymbol()
            }

            binding.tvDateRepay.text = it?.bill?.repayment_time?.serverStamp2Date()

            it?.money?.takeIf { it.isNotEmpty() }?.let {
                binding.itemAmount.content.text = it.toBigDecimal().formatAmountWithSymbol()
            }
            it?.bill?.repayment_time?.takeIf { it.isNotEmpty() }?.let {
                binding.itemDateApply.content.text = it.serverStamp2Date()
            }

            it?.bill?.serviceFee?.takeIf { it.isNotEmpty() }?.let {
                binding.itemFee.content.text = it.toBigDecimal().formatAmountWithSymbol()
            }
//            binding.itemAmount.content.text = it?.money?.toBigDecimal().formatAmountWithSymbol()
//            binding.itemDateApply.content.text = it?.bill?.repayment_time?.serverStamp2Date()

            binding.itemCommission.content.text = it?.commission?.toBigDecimal()?.formatAmountWithSymbol()
//            binding.itemFee.content.text = it?.bill?.serviceFee?.toBigDecimal().formatAmountWithSymbol()


        }
        viewModel.getPayChannel {
//            SPUtils.getInstance(Application.instance).put(ConstantKey.PAY_TARGET,it.target)
            it.target?.let {
                Application.instance.payTarget = it
            }

        }
        binding.refreshLayout.setOnRefreshListener { viewModel.currentOrder(false) }

    }

    override fun onResume() {
        super.onResume()
        viewModel.currentOrder()
        viewModel.getPayTarget()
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