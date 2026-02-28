package com.project.cashwallet.ui.auth.vm

import android.os.Bundle
import androidx.lifecycle.MutableLiveData
import com.project.lib.base.ui.mvvm.viewmodel.BaseBundleViewModel
import com.project.lib.constants.Extra

class PolicyVM(bundle: Bundle?) : BaseBundleViewModel(bundle) {
    val title = MutableLiveData(bundle?.getString(Extra.TITLE) ?: "")
    val content = MutableLiveData(bundle?.getString(Extra.CONTENT) ?: "")
}