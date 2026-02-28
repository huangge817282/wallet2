package com.project.purplewella.ui.me.vm

import android.view.View
import com.project.lib.base.ui.mvvm.viewmodel.BaseViewModel
import com.project.lib.util.AppUtil

class ContactVM : BaseViewModel() {
    fun copy(v: View){
        AppUtil.copy2Clipboard(v.context, "", "Copy Success")
    }
}