package com.project.cashwallet.ui.bill.ac

import com.didi.drouter.annotation.Router
import com.project.cashwallet.BR
import com.project.cashwallet.R
import com.project.cashwallet.app.formatAmount
import com.project.cashwallet.app.formatAmountWithSymbol
import com.project.cashwallet.app.serverDate2Date
import com.project.cashwallet.databinding.AcBillConfirmBinding
import com.project.cashwallet.ui.bill.vm.BillConfirmVM
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.lib.util.ViewUtil
import com.project.lib.util.getColor
import java.math.BigDecimal

@Router(path = "/billConfirm")
class BillConfirmActivity : BaseMvvmActivity<AcBillConfirmBinding, BillConfirmVM>() {
    override fun getLayoutId(): Int = R.layout.ac_bill_confirm

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<BillConfirmVM> = BillConfirmVM::class.java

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
        binding.itemAmount.label.setText(R.string.label_item_amount_loan)
        binding.itemAmount2Account.label.setText(R.string.label_item_amount_to_account)
        binding.itemDay.label.setText(R.string.label_item_loan_day)
        binding.itemDateRefund.label.setText(R.string.label_item_refund_date)

    }

    override fun onViewModelReady() {
        viewModel.currentOrder.observe(this) {
            binding.tvAmount.text = it.money?.toBigDecimal().formatAmountWithSymbol()
            binding.tvLoanDay.text = getString(R.string.format_days, it.loan_time)
            binding.tvReplacement.text = it.repay_money.formatAmount()
            binding.itemAmount.content.text = it.money?.toBigDecimal().formatAmountWithSymbol()
            binding.itemAmount2Account.content.text =
                ((it.money?.toBigDecimal() ?: BigDecimal.ZERO) - (it.serviceFee ?: BigDecimal.ONE)).formatAmountWithSymbol()
            binding.itemDay.content.text = getString(R.string.format_days, it.loan_time)
            binding.itemDateRefund.content.text = it.repayment_time.serverDate2Date()
        }
    }

    override fun isImmersionBarEnabled() = true

}