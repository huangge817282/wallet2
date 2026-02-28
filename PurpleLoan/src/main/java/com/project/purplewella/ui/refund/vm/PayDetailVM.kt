package com.project.purplewella.ui.refund.vm

import android.os.Bundle
import androidx.lifecycle.MutableLiveData
import com.project.purplewella.bean.PayDetailEntity
import com.project.lib.base.ui.mvvm.viewmodel.BaseBundleViewModel
import com.project.lib.constants.Extra

class PayDetailVM(bundle: Bundle) : BaseBundleViewModel(bundle) {

    val payDetailEntity = MutableLiveData(bundle.getSerializable(Extra.DATA) as PayDetailEntity)

}