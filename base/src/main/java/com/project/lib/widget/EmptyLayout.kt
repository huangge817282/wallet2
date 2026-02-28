package com.project.lib.widget

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.core.view.NestedScrollingChild3
import androidx.core.view.NestedScrollingChildHelper
import androidx.databinding.DataBindingUtil
import com.project.lib.R
import com.project.lib.databinding.LayoutBaseEmptyLoadingBinding
import com.project.lib.util.DensityUtil

/**
 * Created by z on 2017/8/23.
 * 加载、空视图
 */
class EmptyLayout @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs), NestedScrollingChild3, EmptyHolder {

    override var status: Int = EmptyStatus.STATUS_LOADING
        set(value) {
            field = value
            visibility = if (field == EmptyStatus.STATUS_HIDE) View.GONE else View.VISIBLE
            statusChange(field)
        }
    override var retryListener: EmptyHolder.OnRetryListener? = null

    private var emptyIcon = 0
    private var mScrollingChildHelper: NestedScrollingChildHelper? = null
    var binding: LayoutBaseEmptyLoadingBinding

    init {
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.layout_base_empty_loading, this, true)
        context.obtainStyledAttributes(attrs, R.styleable.EmptyLayout).apply {
            binding.emptyLayout.setBackgroundColor(getColor(R.styleable.EmptyLayout_background_color, Color.WHITE))
            recycle()
        }
        binding.rlEmptyContainer.setOnClickListener { view: View? -> retryListener?.onRetry() }
    }

    /**
     * 隐藏视图
     */
    fun hide() {
        statusChange(EmptyStatus.STATUS_HIDE)
    }

    override fun onHide() {
    }

    override fun onLoading() {
        binding.rlEmptyContainer.visibility = GONE
        binding.emptyLoading.visibility = VISIBLE
    }

    override fun onNoNetwork() {
        binding.statusIv.setImageResource(0)
        binding.statusTv.text = resources.getString(R.string.reload)
        val layoutParams2 = binding.statusTv.layoutParams as LinearLayout.LayoutParams
        layoutParams2.topMargin = DensityUtil.dp2px(resources, 2f)
        binding.statusTv.setTextColor(resources.getColor(R.color.empty_tips_txt))
        binding.emptyLoading.visibility = GONE
        binding.rlEmptyContainer.visibility = VISIBLE
    }

    override fun onNoData() {
        binding.statusIv.setImageResource(if (emptyIcon != 0) emptyIcon else 0)
        val layoutParams1 = binding.statusTv.layoutParams as LinearLayout.LayoutParams
        layoutParams1.topMargin = DensityUtil.dp2px(resources, 2f)
        binding.statusTv.setTextColor(resources.getColor(R.color.empty_tips_txt))
        binding.emptyLoading.visibility = GONE
        binding.rlEmptyContainer.visibility = VISIBLE
    }

    override fun onFailed() {
        binding.statusIv.setImageResource(if (emptyIcon != 0) emptyIcon else 0)
        binding.statusTv.text = resources.getString(R.string.connect_error_reload_txt)
        val layoutParams3 = binding.statusTv.layoutParams as LinearLayout.LayoutParams
        layoutParams3.topMargin = DensityUtil.dp2px(resources, 2f)
        binding.statusTv.setTextColor(resources.getColor(R.color.empty_tips_txt))
        binding.emptyLoading.visibility = GONE
        binding.rlEmptyContainer.visibility = VISIBLE
    }

    override fun onDeveloping() {
        binding.statusIv.setImageResource(0)
        val layoutParams4 = binding.statusTv.layoutParams as LinearLayout.LayoutParams
        layoutParams4.topMargin = DensityUtil.dp2px(resources, 41f)
        binding.statusTv.setTextColor(resources.getColor(R.color.color_333))
        binding.statusTv.text = resources.getString(R.string.function_developing)
        binding.emptyLoading.visibility = GONE
        binding.rlEmptyContainer.visibility = VISIBLE
    }

    /**
     * 设置异常消息
     *
     * @param msg 显示消息
     */
    override fun setEmptyMessage(msg: String?) {
        binding.statusTv.text = msg
    }

    override fun setShowEmptyIcon(id: Int) {
        emptyIcon = id
        binding.statusIv.setImageResource(id)
    }

    fun hideErrorIcon(resId: Int) {
        binding.statusIv.setImageResource(resId)
    }

//    /**
//     * 设置重试监听器
//     *
//     * @param retryListener 监听器
//     */
//    fun setRetryListener(retryListener: OnRetryListener?) {
//        mOnRetryListener = retryListener
//    }

    override fun dispatchNestedScroll(
        dxConsumed: Int, dyConsumed: Int, dxUnconsumed: Int, dyUnconsumed: Int, offsetInWindow: IntArray?, type: Int,
        consumed: IntArray
    ) {
        scrollingChildHelper.dispatchNestedScroll(
            dxConsumed, dyConsumed,
            dxUnconsumed, dyUnconsumed, offsetInWindow, type, consumed
        )
    }

    override fun startNestedScroll(axes: Int, type: Int): Boolean {
        return scrollingChildHelper.startNestedScroll(axes, type)
    }

    override fun stopNestedScroll(type: Int) {
        scrollingChildHelper.stopNestedScroll(type)
    }

    override fun hasNestedScrollingParent(type: Int): Boolean {
        return scrollingChildHelper.hasNestedScrollingParent()
    }

    override fun dispatchNestedScroll(dxConsumed: Int, dyConsumed: Int, dxUnconsumed: Int, dyUnconsumed: Int, offsetInWindow: IntArray?, type: Int): Boolean {
        return scrollingChildHelper.dispatchNestedScroll(
            dxConsumed, dyConsumed,
            dxUnconsumed, dyUnconsumed, offsetInWindow, type
        )
    }

    override fun dispatchNestedPreScroll(dx: Int, dy: Int, consumed: IntArray?, offsetInWindow: IntArray?, type: Int): Boolean {
        return scrollingChildHelper.dispatchNestedPreScroll(
            dx, dy, consumed, offsetInWindow,
            type
        )
    }

    private val scrollingChildHelper: NestedScrollingChildHelper
        get() {
            if (mScrollingChildHelper == null) {
                mScrollingChildHelper = NestedScrollingChildHelper(this)
            }
            return mScrollingChildHelper!!
        }

}