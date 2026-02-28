package com.project.purplewella.ui.widget

import android.app.Activity
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import com.chad.library.adapter.base.BaseQuickAdapter
import com.chad.library.adapter.base.viewholder.BaseViewHolder
import com.project.lib.util.SPUtils
import com.project.purplewella.R
import com.project.purplewella.app.Application
import com.project.purplewella.app.ConstantKey
import com.project.purplewella.bean.LanguageOption
import com.project.purplewella.databinding.PopSelectLanguageBinding
import com.project.purplewella.ui.widget.BasePopEx

class SelectLangPop(activity: Activity, languagesList: MutableList<LanguageOption>) :
    BasePopEx<PopSelectLanguageBinding>(activity, R.layout.pop_select_language) {

    init {
        binding.tvCancel.setOnClickListener { dismiss() }
        binding.rv.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = object :
                BaseQuickAdapter<LanguageOption, BaseViewHolder>(R.layout.item_language_option) {
                override fun convert(holder: BaseViewHolder, item: LanguageOption) {
//                    holder.setImageResource(
//                        R.id.tvChoose,
//                        if (item.switch == 0) R.mipmap.switch_language_off else R.mipmap.switch_language_on
//                    )
                    holder.setText(R.id.tvLanguage, item.displayTxt)

                }
            }.apply {
                setOnItemClickListener { adapter, view, position ->
                    val aa =getItem(position)
                    val bb =getItem(position).langMark()
                    Application.instance.defaultLang = getItem(position).langMark()
                    binding.tvCancel.text = Application.instance.getString(R.string.cancel)
//                    view.findViewById<ImageView>(R.id.tvChoose)
//                        .setImageResource(R.mipmap.switch_language_on)

                    SPUtils.getInstance(Application.instance)
                        .put(ConstantKey.SELECT_LANGUAGE, getItem(position).langStr())

                    notifyDataSetChanged()
                }
                setNewInstance(languagesList)
            }
        }
    }
}