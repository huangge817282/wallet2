package com.project.lib.base.ui

import com.project.lib.widget.LoadingDialog
import me.jessyan.autosize.internal.CustomAdapt

interface UIHost : CustomAdapt {

    var loadingDialog: LoadingDialog?

    fun isRegisterEventBus(): Boolean = false

    /**
     * 是否可以使用沉浸式
     * Is immersion bar enabled boolean.
     *
     * @return the boolean
     */
    fun isImmersionBarEnabled(): Boolean = false

    fun requireLoadingDialog(): LoadingDialog

    override fun isBaseOnWidth(): Boolean = true

    /**
     * 这里使用 iPhone 的设计图, iPhone 的设计图尺寸为 750px * 1334px, 因为这个页面使用副单位进行布局
     * 所以可以直接以像素作为单位返回设计图的尺寸
     *
     *
     * 返回设计图上的设计尺寸
     * [.getSizeInDp] 须配合 [.isBaseOnWidth] 使用, 规则如下:
     * 如果 [.isBaseOnWidth] 返回 `true`, [.getSizeInDp] 则应该返回设计图的总宽度
     * 如果 [.isBaseOnWidth] 返回 `false`, [.getSizeInDp] 则应该返回设计图的总高度
     * 如果您不需要自定义设计图上的设计尺寸, 想继续使用在 AndroidManifest 中填写的设计图尺寸, [.getSizeInDp] 则返回 `0`
     *
     * @return 设计图上的设计尺寸
     */
    override fun getSizeInDp(): Float = 0F

}