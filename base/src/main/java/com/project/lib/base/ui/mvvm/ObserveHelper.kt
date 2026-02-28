package com.project.lib.base.ui.mvvm

import android.app.Activity
import android.content.Intent
import androidx.fragment.app.Fragment
import androidx.lifecycle.LifecycleOwner
import com.project.lib.base.ui.mvvm.viewmodel.BaseViewModel
import com.project.lib.helper.ActivityHelper
import com.project.lib.widget.EmptyHolder

import com.project.lib.widget.LoadingDialog

object ObserveHelper {
    fun commonBind(
        viewModel: BaseViewModel,
        lifecycleOwner: LifecycleOwner,
        emptyHolder: EmptyHolder? = null,
        loadingDialog: () -> LoadingDialog?
    ) {
        viewModel.intentEvent.observe(
            lifecycleOwner
        ) { intentEvent: IntentEvent -> ActivityHelper.startActivityForResult(lifecycleOwner, intentEvent.intent, intentEvent.code) }
        viewModel.emptyStatus.observe(lifecycleOwner) { status: Int -> emptyHolder?.status = status }
        viewModel.emptyMsg.observe(lifecycleOwner) { msg: String? -> emptyHolder?.setEmptyMessage(msg) }
        viewModel.finishSignal.observe(lifecycleOwner) { intent: Intent? ->
            var activity: Activity? = null
            if (lifecycleOwner is Activity) activity = lifecycleOwner else if (lifecycleOwner is Fragment) activity =
                lifecycleOwner.requireActivity()
            if (activity == null) return@observe
            activity.setResult(Activity.RESULT_OK, intent)
            activity.finish()
        }
        viewModel.showLoading.observe(lifecycleOwner) { show: Boolean ->
            loadingDialog()?.apply {
                if (show) {
                    if (!isShowing) show()
                } else {
                    if (isShowing) dismiss()
                }
            }
        }
    }

    @JvmStatic
    fun BaseMvvmFragment<*, *>.commonBindFragment() {
        if (parentFragment is BaseMvvmFragment<*, *>) {
            if ((parentFragment as BaseMvvmFragment<*, *>?)!!.getViewModelClass() != viewModel.javaClass) {
                commonBind(viewModel, this, emptyHolder) { requireLoadingDialog() }
            }
        } else {
            if (host is BaseMvvmActivity<*, *>) {
                if ((host as BaseMvvmActivity<*, *>?)!!.getViewModelClass() != getViewModelClass()) {
                    commonBind(viewModel, this, emptyHolder) { requireLoadingDialog() }
                } else {
                    if (!requiredAcViewModel()) commonBind(viewModel, this, emptyHolder) { requireLoadingDialog() }
                }
            } else commonBind(viewModel, this, emptyHolder) { requireLoadingDialog() }
        }
    }
}