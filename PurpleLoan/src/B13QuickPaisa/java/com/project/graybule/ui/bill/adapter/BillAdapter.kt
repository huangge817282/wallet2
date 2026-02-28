package com.project.purplewella.ui.bill.adapter

import android.annotation.SuppressLint
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.BaseViewHolder
import com.project.purplewella.R
import com.project.purplewella.app.formatAmountWithSymbol
import com.project.purplewella.app.serverStamp2Date
import com.project.purplewella.app.str2Percent
import com.project.purplewella.bean.OrderItem

class BillAdapter(refund: (OrderItem) -> Unit) :
    BaseQuickAdapter<OrderItem, BaseViewHolder>(R.layout.item_bill) {

    init {
        addChildClickViewIds(R.id.tvRefund)
        setOnItemChildClickListener { _, view, position ->
            if (view.id == R.id.tvRefund) {
                var item = getItem(position)
                refund(getItem(position))
            }
        }
    }

    @SuppressLint("SetTextI18n")
    override fun convert(holder: BaseViewHolder, item: OrderItem) {
        holder.setGone(R.id.tvRefund, item.status == 2)
        holder.getView<ViewGroup>(R.id.rlLoanDa).apply {
            visibility = if (item.status != 2) View.VISIBLE else View.GONE
        }

        holder.getView<ViewGroup>(R.id.itemAmountLoan).apply {
//            visibility = if (item.status == 2) View.VISIBLE else View.GONE
            findViewById<TextView>(R.id.content).text =
                context.getString(R.string.label_item_amount_loan)
            findViewById<TextView>(R.id.label).apply {
//                typeface = ResourcesCompat.getFont(context, R.font.din_bold)
            }.text = item.money.toBigDecimalOrNull()
                .formatAmountWithSymbol()
        }
        holder.getView<ViewGroup>(R.id.itemLoanTerm).apply {
            findViewById<TextView>(R.id.content).text =
                context.getString(R.string.label_item_loan_day)
            findViewById<TextView>(R.id.label).text =
                String.format(resources.getString(R.string.loan_day), item.time)
        }
        holder.getView<ViewGroup>(R.id.itemAmount).apply {
            findViewById<TextView>(R.id.content).text =
                context.getString(R.string.Amount_to_be_repaid)
            findViewById<TextView>(R.id.label).text =
                item.repay_money.toBigDecimal().formatAmountWithSymbol()
        }
        holder.getView<ViewGroup>(R.id.itemRepaymentDate).apply {
            findViewById<TextView>(R.id.content).text =
                context.getString(R.string.label_item_refund_date)
            findViewById<TextView>(R.id.label).text = item.repayment_time.serverStamp2Date()
        }

        if (item.next_loan.isNotEmpty()) {
            holder.getView<TextView>(R.id.tv_value1).text =
                item.next_loan.toBigDecimal().formatAmountWithSymbol()
        }
        if (item.approval_rate.isNotEmpty()) {
            holder.getView<TextView>(R.id.tv_value2).text =
                item.approval_rate.str2Percent()
        }
        if (item.next_loan_period.isNotEmpty()) {
            holder.getView<TextView>(R.id.tv_value3).text =
                String.format(context.getString(R.string.loan_day), item.next_loan_period)
        }

    }

}
