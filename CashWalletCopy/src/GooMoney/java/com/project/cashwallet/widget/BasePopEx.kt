package com.project.cashwallet.widget

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.view.WindowManager
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import androidx.annotation.LayoutRes
import androidx.databinding.ViewDataBinding
import com.project.cashwallet.R

abstract class BasePopEx<DataBinding : ViewDataBinding>(
    activity: Activity,
    @LayoutRes layoutId: Int,
    width: Int = WindowManager.LayoutParams.MATCH_PARENT, height: Int = WindowManager.LayoutParams.MATCH_PARENT
) : BasePop<DataBinding>(activity, layoutId, width, height) {
    override val enterAnim: Animation? = AnimationUtils.loadAnimation(activity, R.anim.center_in)
    override val exitAnim: Animation? = AnimationUtils.loadAnimation(activity, R.anim.center_out)
    override val gravity: Int = Gravity.CENTER

    init {
        contentView.setOnClickListener { dismiss() }
    }
}