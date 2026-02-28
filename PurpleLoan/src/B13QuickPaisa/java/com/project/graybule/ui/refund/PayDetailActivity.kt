package com.project.purplewella.ui.refund

import android.annotation.SuppressLint
import android.view.View
import com.didi.drouter.annotation.Router
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.lib.util.AppUtil
import com.project.lib.util.load
import com.project.purplewella.BR
import com.project.purplewella.R
import com.project.purplewella.app.formatAmountWithSymbol
import com.project.purplewella.databinding.AcPayDetailBinding
import com.project.purplewella.ui.refund.vm.PayDetailVM

@Router(path = "/payDetail")
class PayDetailActivity : BaseMvvmActivity<AcPayDetailBinding, PayDetailVM>() {
    override fun getLayoutId(): Int = R.layout.ac_pay_detail

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<PayDetailVM> = PayDetailVM::class.java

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

        binding.layAccountNo.label.setText(R.string.pay_clabe)
        binding.layAmount.label.setText(R.string.label_item_amount_repayment)
        binding.layOrderNo.label.setText(R.string.pay_order_id)

        binding.layOrderNo.copy.visibility = View.GONE

        binding.layAccountNo.copy.setOnClickListener {
            AppUtil.copy2Clipboard(
                this,
                viewModel.payDetailEntity.value?.reference ?: "",
                getString(R.string.copy_success)
            )
        }

        binding.layAmount.copy.setOnClickListener {
            AppUtil.copy2Clipboard(
                this,
                viewModel.payDetailEntity.value?.money ?: "",
                getString(R.string.copy_success)
            )
        }
    }

    override fun onViewModelReady() {
        binding.refreshLayout.isEnabled = false

        viewModel.payDetailEntity.observe(this) { it ->
            if (it.name.isNullOrEmpty()) return@observe

//            binding.tvTitle.text = it.name
            if ("Paycash".equals(it?.name, true)) {
                binding.tvTitle.text = "Paycash"
                binding.tvRepayDate.text = "Paycash"
                binding.tvKey1.setBackgroundResource(R.mipmap.bank_logo_paycash)
                binding.llPingZheng.visibility = View.VISIBLE
                if (it?.path.isNullOrEmpty()) {
                    binding.llPingZheng.visibility = View.GONE
                } else {
                    binding.llPingZheng.visibility = View.VISIBLE
                    binding.ivPingZheng.load(it.path)
                }
            } else if ("stp".equals(it?.name, true)) {
                binding.tvTitle.text = "STP"
                binding.tvRepayDate.text = "STP"
                binding.tvKey1.setBackgroundResource(R.mipmap.bank_logo_stp)
                binding.llPingZheng.visibility = View.GONE
            }
//            binding.tvRepayDate.text = it.name
//            binding.tvAmount.text = it.money?.toBigDecimal().formatAmountWithSymbol()

            if (it.money?.isNotEmpty() == true) {
                binding.tvAmount.text = it.money.toBigDecimal().formatAmountWithSymbol()
            }

            binding.layAccountNo.content.text = it.reference
//            binding.layAmount.content.text = it.money?.toBigDecimal().formatAmountWithSymbol()
            if (it.money?.isNotEmpty() == true) {
                binding.layAmount.content.text = it.money.toBigDecimal().formatAmountWithSymbol()
            }
            binding.layOrderNo.content.text = it.barcode

        }

    }

    override fun isImmersionBarEnabled() = true

}