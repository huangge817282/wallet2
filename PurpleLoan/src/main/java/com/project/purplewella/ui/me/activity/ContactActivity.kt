package com.project.purplewella.ui.me.activity

import com.didi.drouter.annotation.Router
import com.project.purplewella.R
import com.project.purplewella.BR
import com.project.purplewella.databinding.AcContactBinding
import com.project.purplewella.databinding.AcFeedbackBinding
import com.project.purplewella.ui.me.vm.ContactVM
import com.project.lib.base.ui.mvvm.BaseMvvmActivity
import com.project.lib.util.ViewUtil

@Router(path = "/contact")
class ContactActivity : BaseMvvmActivity<AcContactBinding, ContactVM>() {
    override fun getLayoutId(): Int = R.layout.ac_contact


    override fun getVariableId(): Int = BR.model

    override fun getViewModelClass(): Class<ContactVM> = ContactVM::class.java

    override fun onViewModelReady() {
        binding.layContent.apply {
            setPaddingRelative(
                paddingStart, paddingTop + ViewUtil.getStatusBarHeight(context), paddingEnd, paddingBottom
            )
        }
    }

    override fun isImmersionBarEnabled(): Boolean = true
}