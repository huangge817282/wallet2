package com.project.cashwallet.widget

import android.app.Activity
import android.util.Log
import androidx.recyclerview.widget.LinearLayoutManager
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.BaseViewHolder
import com.project.cashwallet.R
import com.project.cashwallet.app.Application
import com.project.cashwallet.bean.LanguageOption
import com.project.cashwallet.databinding.PopSelectLanguageBinding

class SelectLangPop(activity: Activity) : BasePopEx<PopSelectLanguageBinding>(activity, R.layout.pop_select_language) {

    init {
        binding.tvCancel.setOnClickListener { dismiss() }
        binding.rv.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = object : BaseQuickAdapter<LanguageOption, BaseViewHolder>(R.layout.item_language_option) {
                override fun convert(holder: BaseViewHolder, item: LanguageOption) {
                    holder.setImageResource(R.id.iv, item.iconId).setText(R.id.tv, item.displayTxt).setGone(
                        R.id.divider, holder.bindingAdapterPosition == data.size - 1
                    )
                    holder.setText(R.id.tvChoose, Application.instance.getString(R.string.btn_choose))
                }
            }.apply {
                addChildClickViewIds(R.id.tvChoose)
                setOnItemChildClickListener { _, _, position ->
                    Application.instance.defaultLang = getItem(position).langMark()
                    binding.tvCancel.text = Application.instance.getString(R.string.btn_cancel)
                    notifyDataSetChanged()
                }
                setNewInstance(Application.instance.supportLang.toMutableList())
            }
        }
    }
}