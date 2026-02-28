package com.project.hugocash.ui.bill.adapter

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.widget.TextView
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.BaseViewHolder
import com.project.hugocash.R
import com.project.hugocash.app.formatAmountWithSymbol
import com.project.hugocash.app.serverStamp2Date
import com.project.hugocash.bean.OrderItem
import android.app.Activity
import android.content.Intent
import android.net.Uri
import com.project.hugocash.BuildConfig

class BillAdapter(refund: (OrderItem) -> Unit) : BaseQuickAdapter<OrderItem, BaseViewHolder>(R.layout.item_bill) {

    init {
        addChildClickViewIds(R.id.tvRefund)
        setOnItemChildClickListener { _, view, position ->
            if (view.id == R.id.tvRefund) {
                var item=getItem(position);
                var url="${BuildConfig.DOMAIN}Repay/fullRepay/oid/${item.oid}.shtml";
                context.startActivity(Intent("android.intent.action.VIEW").setData(Uri.parse(url)))
            }
        }
    }

    @SuppressLint("SetTextI18n")
    override fun convert(holder: BaseViewHolder, item: OrderItem) {
        holder.setGone(R.id.tvRefund, item.status == 2)
        holder.getView<ViewGroup>(R.id.itemAmountLoan).apply {
            findViewById<TextView>(R.id.label).text = context.getString(R.string.label_item_amount_loan)
            findViewById<TextView>(R.id.content).text = item.money.toBigDecimalOrNull().formatAmountWithSymbol()
        }
        holder.getView<ViewGroup>(R.id.itemDay).apply {
            findViewById<TextView>(R.id.label).text = context.getString(R.string.label_item_loan_day)
            findViewById<TextView>(R.id.content).text = "${item.time} Days"
        }
        holder.getView<ViewGroup>(R.id.itemAmountRefund).apply {
            findViewById<TextView>(R.id.label).text =  context.getString(R.string.label_item_amount_repaid)
            findViewById<TextView>(R.id.content).text = item.repay_money.formatAmountWithSymbol()
        }
        holder.getView<ViewGroup>(R.id.itemDateRefund).apply {
            findViewById<TextView>(R.id.label).text = context.getString(R.string.label_item_refund_date)
            findViewById<TextView>(R.id.content).text = item.repayment_time.serverStamp2Date()
        }
    }

}
