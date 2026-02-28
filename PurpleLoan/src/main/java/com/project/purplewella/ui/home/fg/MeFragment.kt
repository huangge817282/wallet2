package com.project.purplewella.ui.home.fg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import com.project.lib.base.ui.mvvm.BaseMvvmFragment
import com.project.lib.util.SPUtils
import com.project.purplewella.BR
import com.project.purplewella.BuildConfig
import com.project.purplewella.R
import com.project.purplewella.app.AppRouter
import com.project.purplewella.app.Application
import com.project.purplewella.app.ConstantKey
import com.project.purplewella.bean.LanguageOption
import com.project.purplewella.databinding.FgMeBinding
import com.project.purplewella.ui.home.vm.HomeVM
import com.project.purplewella.ui.widget.SelectLangPop
import org.json.JSONObject

class MeFragment : BaseMvvmFragment<FgMeBinding, HomeVM>() {

//    private val servicePop by lazy { ServicePop(requireActivity()) }

    private val langPop by lazy {

        val defaultLan = SPUtils.getInstance(Application.instance)
            .getString(ConstantKey.DEFAULT_LANGUAGE, "Spanish")

        val selectLan = SPUtils.getInstance(Application.instance)
            .getString(ConstantKey.SELECT_LANGUAGE, "")

        val selLanguage = if (selectLan.isNullOrEmpty()) {
            defaultLan
        } else {
            selectLan
        }

        val defaultList = Application.instance.supportLang

        val mutableLanguageOptions: MutableList<LanguageOption> = defaultList.toMutableList()
        mutableLanguageOptions.forEachIndexed { index, languageOption ->
            if (selLanguage == languageOption.langStr()) {
                languageOption.switch = 1
            } else {
                languageOption.switch = 0
            }
        }
        SelectLangPop(
            requireActivity(),
            mutableLanguageOptions
        ).apply { setOnDismissListener { dismiss() } }


    }

    override fun getLayoutId(): Int = R.layout.fg_me

    override fun onActivityReady() {
    }

    override fun convertContent(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ) {
    }

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<HomeVM> = HomeVM::class.java

    override fun onViewModelReady() {
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart,
                paddingTop,
                paddingEnd,
                paddingBottom
            )
        }

//        binding.tvCountry.text = BuildConfig.PHONECODE

        binding.layOrders.setOnClickListener {
            AppRouter.billList(it.context)
            val props = JSONObject()
            props.put("Orders", "查看历史和当前贷款详情")
            props.put("登录账号", Application.instance.getUser())
            Application.instance.mp.track("贷款订单", props)
        }
        binding.layService.setOnClickListener {
//            viewModel.contact { result ->
//                servicePop.setupCopyContent(result.phone_number, result.whatapp).show(it)
//            }
            val url = "https://go.crisp.chat/chat/embed/?website_id=5d59efbb-e153-47d5-baff-01ca3faa596b"
            goBowser(url)

            val props = JSONObject()
            props.put("Service", "点击客服")
            props.put("登录账号", Application.instance.getUser())
            Application.instance.mp.track("客服", props)

        }
        binding.layFeedback.setOnClickListener { AppRouter.feedback(it.context) }
        binding.layLanguage.setOnClickListener {
            langPop.show(requireView())
        }

        viewModel.userName.observe(this) {
            binding.tvAccount.text = "${BuildConfig.PHONECODE} $it"
        }
    }
}