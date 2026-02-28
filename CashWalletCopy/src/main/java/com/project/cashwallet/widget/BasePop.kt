package com.project.cashwallet.widget

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.animation.Animation
import android.widget.PopupWindow
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding

abstract class BasePop<DataBinding : ViewDataBinding>(
    private val activity: Activity,
    @LayoutRes layoutId: Int,
    width: Int = WindowManager.LayoutParams.WRAP_CONTENT,
    height: Int = WindowManager.LayoutParams.WRAP_CONTENT
) : PopupWindow(width, height) {
    val binding: DataBinding = DataBindingUtil.inflate(LayoutInflater.from(activity), layoutId, null, false)
    protected open val autoDim: Boolean = false
    protected open val bgDrawable: Drawable = ColorDrawable()
    abstract val enterAnim: Animation?
    abstract val exitAnim: Animation?
    abstract val gravity: Int

    init {
        initConfig()
    }

    private fun initConfig() {
        contentView = binding.root
        isFocusable = true
        isOutsideTouchable = true
        setBackgroundDrawable(bgDrawable)
//        onContentReady()
    }

//    abstract fun onContentReady()

    open fun show(parent: View, x: Int = 0, y: Int = 0) {
        if (autoDim) lightOn(false)
        showAtLocation(parent, gravity, x, y)
        enterAnim?.apply { contentView.startAnimation(this) }
    }

    fun lightOn(lightOn: Boolean) {
        if (!activity.isFinishing) activity.window.apply {
            attributes = attributes.apply {
                addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                alpha = if (lightOn) 1f else 0.4f
            }
        }
    }

    override fun dismiss() {
        if (exitAnim == null) {
            superDismiss()
            return
        }
        exitAnim?.apply {
            setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(p0: Animation?) {
                }

                override fun onAnimationEnd(p0: Animation?) {
                    if (autoDim) lightOn(true)
                    superDismiss()
                }

                override fun onAnimationRepeat(p0: Animation?) {
                }

            })
            contentView.startAnimation(this)
        }

    }

    fun superDismiss() = super.dismiss()
}