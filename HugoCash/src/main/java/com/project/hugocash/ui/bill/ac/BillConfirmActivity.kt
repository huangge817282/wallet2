package com.project.hugocash.ui.bill.ac

import android.annotation.SuppressLint
import com.didi.drouter.annotation.Router
import com.project.hugocash.BR
import com.project.hugocash.R
import com.project.hugocash.app.formatAmount
import com.project.hugocash.app.formatAmountWithSymbol
import com.project.hugocash.app.serverDate2Date
import com.project.hugocash.databinding.AcBillConfirmBinding
import com.project.hugocash.ui.bill.vm.BillConfirmVM
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.lib.util.ViewUtil
import java.math.BigDecimal

@Router(path = "/billConfirm")
class BillConfirmActivity : BaseMvvmActivity<AcBillConfirmBinding, BillConfirmVM>() {
    override fun getLayoutId(): Int = R.layout.ac_bill_confirm

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<BillConfirmVM> = BillConfirmVM::class.java

    @SuppressLint("SetTextI18n")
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
        binding.itemAmount.label.text = "Loan amount"
        binding.itemBePaid.label.text = "Credited Amount"
        binding.itemDay.label.text = "loan term"
        binding.itemDateRefund.label.text = "Repayment Date"
    }

    override fun onViewModelReady() {
        viewModel.currentOrder.observe(this) {
            binding.tvAmount.text = it.money?.toBigDecimal().formatAmountWithSymbol()
            binding.itemAmount.content.text = it.money?.toBigDecimal().formatAmountWithSymbol()
            binding.itemBePaid.content.text =
                ((it.money?.toBigDecimal() ?: BigDecimal.ZERO) - (it.serviceFee ?: BigDecimal.ONE)).formatAmountWithSymbol()
            binding.itemDay.content.text = "${it.loan_time} Days"
            binding.itemDateRefund.content.text = it.repayment_time.serverDate2Date()
        }
    }

    override fun isImmersionBarEnabled() = true

}