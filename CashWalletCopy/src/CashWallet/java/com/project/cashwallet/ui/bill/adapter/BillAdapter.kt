package com.project.cashwallet.ui.bill.adapter

import android.view.ViewGroup
import android.widget.TextView
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.BaseViewHolder
import com.project.cashwallet.R
import com.project.cashwallet.app.formatAmountWithSymbol
import com.project.cashwallet.app.serverStamp2Date
import com.project.cashwallet.bean.OrderItem

class BillAdapter(refund: (OrderItem) -> Unit) : BaseQuickAdapter<OrderItem, BaseViewHolder>(R.layout.item_bill) {

    init {
        addChildClickViewIds(R.id.tvRefund)
        setOnItemChildClickListener { _, view, position ->
            if (view.id == R.id.tvRefund) refund(getItem(position))
        }
    }

    override fun convert(holder: BaseViewHolder, item: OrderItem) {
        holder.setGone(R.id.tvRefund, item.status == 2)
        holder.getView<ViewGroup>(R.id.itemAmountLoan).apply {
            findViewById<TextView>(R.id.label).text = context.getString(R.string.label_item_amount_loan)
//            findViewById<TextView>(R.id.content).text = item.money?.toBigDecimal().formatAmountWithSymbol()
            item.money?.let {
                findViewById<TextView>(R.id.content).text = it.toBigDecimal().formatAmountWithSymbol()
            }
        }
        holder.getView<ViewGroup>(R.id.itemDay).apply {
            findViewById<TextView>(R.id.label).text = context.getString(R.string.label_item_loan_day)
            findViewById<TextView>(R.id.content).text = context.getString(R.string.format_days, item.time)
        }
        holder.getView<ViewGroup>(R.id.itemAmountRefund).apply {
            findViewById<TextView>(R.id.label).text = context.getString(R.string.label_item_amount_loan)
//            findViewById<TextView>(R.id.content).text = item.repay_money?.formatAmountWithSymbol()
            item.repay_money?.let {
                findViewById<TextView>(R.id.content).text = it.formatAmountWithSymbol()
            }
        }
        holder.getView<ViewGroup>(R.id.itemDateRefund).apply {
            findViewById<TextView>(R.id.label).text = context.getString(R.string.label_item_refund_date)
//            findViewById<TextView>(R.id.content).text = item.repayment_time?.serverStamp2Date()
            item.repayment_time?.let {
                findViewById<TextView>(R.id.content).text = it.serverStamp2Date()
            }
        }
    }

}
