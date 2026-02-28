package com.project.purplewella.ui.bill.vm

import android.os.Bundle
import androidx.lifecycle.MutableLiveData
import com.project.purplewella.bean.CurrentOrder
import com.project.lib.base.ui.mvvm.viewmodel.BaseBundleViewModel
import com.project.lib.constants.Extra

class BillConfirmVM(bundle: Bundle) : BaseBundleViewModel(bundle) {
    val currentOrder = MutableLiveData(bundle.getSerializable(Extra.DATA) as CurrentOrder)
}