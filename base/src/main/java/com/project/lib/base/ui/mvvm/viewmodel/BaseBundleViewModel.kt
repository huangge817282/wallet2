package com.project.lib.base.ui.mvvm.viewmodel

import android.os.Bundle

open class BaseBundleViewModel(bundle: Bundle?) : BaseViewModel() {
    var bundle: Bundle = bundle ?: Bundle()
}