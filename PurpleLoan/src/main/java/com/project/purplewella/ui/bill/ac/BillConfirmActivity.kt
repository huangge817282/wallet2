package com.project.purplewella.ui.bill.ac

import android.annotation.SuppressLint
import android.graphics.Typeface
import com.didi.drouter.annotation.Router
import com.project.purplewella.BR
import com.project.purplewella.R
import com.project.purplewella.app.formatAmountWithSymbol
import com.project.purplewella.app.serverDate2Date
import com.project.purplewella.app.serverStamp2Date
import com.project.purplewella.databinding.AcBillConfirmBinding
import com.project.purplewella.ui.bill.vm.BillConfirmVM
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.lib.util.ViewUtil
import com.project.lib.util.getColor
import com.project.purplewella.app.data2YmdDate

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
                paddingTop,
                paddingEnd,
                paddingBottom
            )
        }

        binding.itemBePaid.label.setText(R.string.label_item_amount_repayment)
        binding.itemDay.label.setText(R.string.label_item_loan_date)

        binding.itemAmount.label.setText(R.string.label_item_amount_loan)
        binding.itemDateApply.label.setText(R.string.label_item_refund_date)
        binding.itemCommission.label.setText(R.string.label_item_commission)
        binding.itemFee.label.setText(R.string.label_item_service_fee)

        binding.itemBePaid.content.setTypeface(null, Typeface.BOLD)
        binding.itemDay.content.setTypeface(null, Typeface.BOLD)

    }

    override fun onViewModelReady() {
        binding.refreshLayout.isEnabled = false
        viewModel.currentOrder.observe(this) {

            it?.repay_money?.takeIf { it.isNotEmpty() }?.let {
                binding.itemBePaid.content.text = it.toBigDecimal().formatAmountWithSymbol()
                binding.tvAmount.text = it.toBigDecimal().formatAmountWithSymbol()
            }
            binding.itemDay.content.text = String.format(resources.getString(R.string.loan_day), it.loan_time)

            if(it.money.isNotEmpty()){
                binding.itemAmount.content.text = it.money.toBigDecimal().formatAmountWithSymbol()
            }
            binding.itemDateApply.content.text = it?.bill?.repayment_time?.serverStamp2Date()
            binding.itemCommission.content.text = it?.commission?.toBigDecimal()?.formatAmountWithSymbol()
            binding.itemFee.content.text = it?.bill?.serviceFee?.toBigDecimal()?.formatAmountWithSymbol()

        }

        binding.refreshLayout.setColorSchemeResources(R.color.colorPrimary)
    }

    override fun isImmersionBarEnabled() = true

}