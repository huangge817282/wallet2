package com.project.hugocash.ui.home.fg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import com.project.hugocash.BR
import com.project.hugocash.R
import com.project.hugocash.app.AppRouter
import com.project.hugocash.databinding.FgMeBinding
import com.project.hugocash.ui.home.vm.HomeVM
import com.project.lib.base.ui.mvvm.BaseMvvmFragment
import com.project.lib.util.ViewUtil

class MeFragment : BaseMvvmFragment<FgMeBinding, HomeVM>() {

//    private val servicePop by lazy { ServicePop(requireActivity()) }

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
                paddingStart,
                paddingTop + ViewUtil.getStatusBarHeight(requireActivity()),
                paddingEnd,
                paddingBottom
            )
        }
        binding.layOrders.setOnClickListener { AppRouter.billList(it.context) }
//        binding.layService.setOnClickListener { servicePop.show(it) }
        binding.layService.setOnClickListener { AppRouter.contact(it.context) }
        binding.layFeedback.setOnClickListener { AppRouter.feedback(it.context) }
    }
}