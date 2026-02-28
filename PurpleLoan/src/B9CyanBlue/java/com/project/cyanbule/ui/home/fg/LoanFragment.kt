package com.project.purplewella.ui.home.fg

import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.style.AbsoluteSizeSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.MarginLayoutParams
import com.project.purplewella.BR
import com.project.purplewella.R
import com.project.purplewella.app.*
import com.project.purplewella.bean.Status
import com.project.purplewella.databinding.FgLoanBinding
import com.project.purplewella.ui.home.vm.HomeVM
import com.project.lib.base.ui.mvvm.BaseMvvmFragment
import com.project.lib.constants.Constants
import com.project.lib.util.SPUtils
import com.project.lib.util.ToastUtilsEx
import com.project.lib.util.ViewUtil
import com.project.lib.util.dp2px
import com.project.lib.util.getColor
import org.json.JSONObject
import java.math.BigDecimal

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

        binding.itemAmount.content.setText(R.string.label_item_amount_loan)
        binding.itemDateApply.content.setText(R.string.label_item_refund_date)
        binding.itemCommission.content.setText(R.string.label_item_commission)
        binding.itemFee.content.setText(R.string.label_item_service_fee)
        binding.itemAmount.content.setTextColor(getColor(R.color.color_ffa030))
        binding.itemAmount.label.setTextColor(getColor(R.color.color_ffa030))
        binding.itemDateApply.content.setTextColor(getColor(R.color.color_3cbbd6))
        binding.itemDateApply.label.setTextColor(getColor(R.color.color_3cbbd6))
        binding.itemCommission.content.setTextColor(getColor(R.color.color_497ecc))
        binding.itemCommission.label.setTextColor(getColor(R.color.color_497ecc))
        binding.itemFee.content.setTextColor(getColor(R.color.color_37e11b))
        binding.itemFee.label.setTextColor(getColor(R.color.color_37e11b))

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
        viewModel.currentOrder.observe(this) {
            binding.refreshLayout.isRefreshing = false

            val expectedLoanAmount = Application.instance.getLoanAmount()
            val quota = (it?.quota?.toBigDecimal()
                ?: expectedLoanAmount?.toBigDecimal()).formatAmountWithSymbol()
            binding.tvQuota.text = quota
            binding.tvQuota2.text = quota

            binding.tvTit.text =
                if (it?.status == Status.VISITOR || it?.status == Status.NONE) getString(R.string.loan_amount) else getString(
                    R.string.Amount_to_be_repaid
                )
            binding.tvTit2.text =
                if (it?.status == Status.VISITOR || it?.status == Status.NONE) getString(R.string.loan_amount) else getString(
                    R.string.Amount_to_be_repaid
                )
            binding.tvTit3.text =
                if (it?.status == Status.VISITOR || it?.status == Status.NONE) getString(R.string.loan_amount) else getString(
                    R.string.Amount_to_be_repaid
                )
            binding.tvRepayment.setBackgroundResource(if (it?.status == Status.EXCEED) R.drawable.btn_repayment_failed else R.drawable.bg_btn)
            binding.scrollView.setBackgroundResource(if (it?.status == Status.EXCEED) R.drawable.bg_loan_delay else R.drawable.bg_loan)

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
                    R.color.textPrimary
                )
            )
            binding.tvRepayAmount.setTextColor(
                if (it?.status == Status.EXCEED) getColor(R.color.white) else getColor(
                    R.color.color_fdff9f
                )
            )
            binding.tvDateRepay.setTextColor(
                if (it?.status == Status.EXCEED) getColor(R.color.text_expired_name) else getColor(
                    R.color.textPrimary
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

            binding.itemAmount.label.text = it?.money?.toBigDecimal()?.formatAmountWithSymbol()
            binding.itemDateApply.label.text = it?.bill?.repayment_time?.serverStamp2Date()

            binding.itemCommission.label.text = it?.commission?.toBigDecimal()?.formatAmountWithSymbol()
            binding.itemFee.label.text =
                it?.bill?.serviceFee?.toBigDecimal()?.formatAmountWithSymbol()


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