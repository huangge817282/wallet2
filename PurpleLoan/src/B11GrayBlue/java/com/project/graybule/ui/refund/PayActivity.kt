package com.project.purplewella.ui.refund

import android.annotation.SuppressLint
import com.didi.drouter.annotation.Router
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.lib.util.ToastUtilsEx
import com.project.purplewella.BR
import com.project.purplewella.R
import com.project.purplewella.app.AppRouter
import com.project.purplewella.app.formatAmountWithSymbol
import com.project.purplewella.app.serverStamp2Date
import com.project.purplewella.databinding.AcPayBinding
import com.project.purplewella.ui.refund.vm.PayVM

@Router(path = "/pay")
class PayActivity : BaseMvvmActivity<AcPayBinding, PayVM>() {
    override fun getLayoutId(): Int = R.layout.ac_pay

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<PayVM> = PayVM::class.java

    @SuppressLint("SetTextI18n")
    override fun onBindingReady() {
        super.onBindingReady()
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart,
                paddingTop,
                paddingEnd,
                paddingBottom
            )
        }

        // 禁用刷新功能
        binding.refreshLayout.isEnabled = false
        // 如果已经触发了刷新动画，取消刷新动画
        binding.refreshLayout.isRefreshing = false
        binding.itemAmountLoan.label.setText("Cantidad del préstamo")
        binding.itemCommission.label.setText("Comisión")
        binding.itemFee.label.setText("Tarifa de servicio")

        //STP 支付 paytype ⽀付⽅式 string Y 1为 pst，2为paycash
        binding.rlSTP.setOnClickListener {
            viewModel.requestPay("2")
        }
        binding.rlPaycash.setOnClickListener {
            viewModel.requestPay("1")
        }

    }

    override fun onViewModelReady() {
        viewModel.repayDetail.observe(this) {

            binding.itemAmountLoan.content.text =
                it.bill?.money?.toBigDecimal().formatAmountWithSymbol()
//            binding.itemBePaid.content.text =
//                ((it.money?.toBigDecimal() ?: BigDecimal.ZERO) - (it.serviceFee ?: BigDecimal.ONE)).formatAmountWithSymbol()


            if (viewModel.delayPay) {
                binding.tvAmount.text = it.delayFee?.toBigDecimal().formatAmountWithSymbol()
                binding.itemCommission.content.text =
                    it?.commission?.toBigDecimal().formatAmountWithSymbol()
                binding.itemFee.content.text = it?.interest?.toInt().formatAmountWithSymbol()
            } else {
//                binding.tvAmount.text = it.needRepayMoney?.toBigDecimal().formatAmountWithSymbol()
                it.needRepayMoney?.takeIf { it.isNotEmpty() }
                    ?.let { binding.tvAmount.text = it.toBigDecimal().formatAmountWithSymbol() }
                binding.itemCommission.content.text =
                    it?.commission?.toBigDecimal().formatAmountWithSymbol()
                binding.itemFee.content.text = it?.interest?.toInt().formatAmountWithSymbol()
            }
            binding.tvRepayDate.text = it?.needRepaymentTime?.serverStamp2Date()

        }

        viewModel.payDetailEntity.observe(this) {
            if (it != null) {
                AppRouter.payDetail(this@PayActivity, it)
            } else {
                ToastUtilsEx.showShort(getString(R.string.pay_channel_error))
            }
        }

    }

    override fun isImmersionBarEnabled() = true

}