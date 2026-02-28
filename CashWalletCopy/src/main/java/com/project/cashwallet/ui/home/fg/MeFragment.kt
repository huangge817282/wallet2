package com.project.cashwallet.ui.home.fg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.project.cashwallet.BR
import com.project.cashwallet.R
import com.project.cashwallet.app.AppRouter
import com.project.cashwallet.app.Application
import com.project.cashwallet.databinding.FgMeBinding
import com.project.cashwallet.ui.home.vm.HomeVM
import com.project.cashwallet.widget.SelectLangPop
import com.project.cashwallet.widget.ServicePop
import com.project.lib.base.ui.mvvm.BaseMvvmFragment
import com.project.lib.util.ViewUtil

class MeFragment : BaseMvvmFragment<FgMeBinding, HomeVM>() {

    private val servicePop by lazy { ServicePop(requireActivity()) }

    override fun getLayoutId(): Int = R.layout.fg_me

    override fun onActivityReady() {
    }

    override fun convertContent(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) {
    }

    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<HomeVM> = HomeVM::class.java

    override fun onViewModelReady() {
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart, paddingTop + ViewUtil.getStatusBarHeight(requireActivity()), paddingEnd, paddingBottom
            )
        }
        binding.layOrders.setOnClickListener {
            AppRouter.billList(it.context)
        }
        binding.layService.setOnClickListener {
            viewModel.contact {result-> servicePop.setupCopyContent(result.phone_number, result.whatapp).show(it) }
        }
        binding.layFeedback.setOnClickListener { AppRouter.feedback(it.context) }
        contentView?.findViewById<View>(R.id.layLanguage)?.setOnClickListener { AppRouter.selLang(it.context) }
    }
}