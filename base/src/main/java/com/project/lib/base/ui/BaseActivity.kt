package com.project.lib.base.ui

import android.R
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.widget.EditText
import androidx.annotation.IdRes
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.gyf.immersionbar.ImmersionBar
import com.project.lib.base.BaseApplication
import com.project.lib.base.ui.mvvm.factory.BundleFactory
import com.project.lib.util.LocaleUtil
import com.project.lib.util.ViewUtil
import com.project.lib.util.hideKeyboard
import com.project.lib.widget.EmptyHolder
import com.project.lib.widget.LoadingDialog
import me.jessyan.autosize.AutoSizeCompat
import org.greenrobot.eventbus.EventBus
import kotlin.math.abs

abstract class BaseActivity<DataBinding : ViewDataBinding> : AppCompatActivity(), UIHost, EmptyHolder.OnRetryListener {

    protected lateinit var binding: DataBinding
    override var loadingDialog: LoadingDialog? = null
    protected val immersionBar: ImmersionBar by lazy { ImmersionBar.with(this) }
    protected var emptyHolder: EmptyHolder? = null
        set(value) {
            field = value?.apply { retryListener = this@BaseActivity }
        }
    protected open var darkFont = true
    private var downTime = 0L
    private var startActivityTimeMs = 0L

//    override fun onSaveInstanceState(outState: Bundle, outPersistentState: PersistableBundle) {
//        super.onSaveInstanceState(outState, outPersistentState)
//        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
//    }
//
//    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
//        super.onRestoreInstanceState(savedInstanceState)
//        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
//    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isRegisterEventBus()) EventBus.getDefault().register(this)
        binding = DataBindingUtil.setContentView(this, getLayoutId())
        onInflateFinished(savedInstanceState)
    }

    private fun onInflateFinished(savedInstanceState: Bundle?) {
        binding.lifecycleOwner = this
        onBindingReady()
        binding.executePendingBindings()
        if (isImmersionBarEnabled()) initImmersionBar()
        try {
            initContent(savedInstanceState)
            onContentReady()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) EventBus.getDefault().unregister(this)
        binding.unbind()
        loadingDialog?.cancel()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            supportFragmentManager.fragments.forEach { fragment -> if (fragment is BackPress) if ((fragment as BackPress).onBackPress()) return true }
        }
        return super.onKeyDown(keyCode, event)
    }

    /**
     * 点击空白处隐藏软键盘
     *
     * @param ev
     * @return
     */
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) {
            val v = currentFocus
            if (isShouldHideKeyboard(v, ev)) hideKeyboard(v)

            val curr = SystemClock.uptimeMillis()
            if (curr - downTime < 300
                || abs(BaseApplication.startActivityTimeMs - curr) < 800
                || abs(startActivityTimeMs - curr) < 800
            ) {
                return false
            }
            downTime = curr
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun attachBaseContext(newBase: Context?) {
        super.attachBaseContext(LocaleUtil.updateLocale(newBase, LocaleUtil.getAppLocal(newBase)))
    }

    /**
     * 设置 app 不随着系统字体的调整而变化
     */
    override fun getResources(): Resources {
        val res = super.getResources()
        if (Looper.myLooper() == Looper.getMainLooper()) AutoSizeCompat.autoConvertDensityOfCustomAdapt(res, this)
        res.updateConfiguration(res.configuration.apply { fontScale = 1f }, res.displayMetrics)
        return res
    }

    @LayoutRes
    protected abstract fun getLayoutId(): Int
    protected abstract fun onBindingReady()

    /**
     * children write activity create logic here
     *
     * @param savedInstanceState
     */
    protected abstract fun initContent(savedInstanceState: Bundle?)
    protected abstract fun onContentReady()

    protected open fun initImmersionBar() = initImmersionBar(darkFont, if (darkFont) 0.2f else 0f)

    protected open fun initImmersionBar(darkFont: Boolean, alpha: Float) {
        immersionBar.statusBarDarkFont(darkFont, alpha).init()
    }

    // 根据 EditText 所在坐标和用户点击的坐标相对比，来判断是否隐藏键盘
    protected open fun isShouldHideKeyboard(v: View?, event: MotionEvent?): Boolean {
        return if (v is EditText) !ViewUtil.isMotionOverlap(event, v) else false
    }


    protected open fun addFragment(@IdRes id: Int, fragment: Fragment) {
        if (supportFragmentManager.fragments.contains(fragment)) return
        supportFragmentManager.beginTransaction().add(id, fragment).commit()
    }

    protected open fun replaceFragment(@IdRes id: Int, fragment: Fragment) {
        if (supportFragmentManager.fragments.contains(fragment)) return
        supportFragmentManager.beginTransaction().replace(id, fragment).commit()
    }

    override fun recreate() {
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        super.recreate()
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }

    @JvmOverloads
    fun adjustPaddingStatusBar(specify: View = binding.root) {
        if (isImmersionBarEnabled()) specify.apply {
            setPaddingRelative(
                paddingStart,
                paddingTop + ViewUtil.getStatusBarHeight(this@BaseActivity),
                paddingTop,
                paddingBottom
            )
        }
    }

    override fun requireLoadingDialog(): LoadingDialog = loadingDialog ?: LoadingDialog(this).apply { loadingDialog = this }

//    override fun getDefaultViewModelProviderFactory(): ViewModelProvider.Factory = BundleFactory(intent.extras)
    override val defaultViewModelProviderFactory: ViewModelProvider.Factory
        get() = BundleFactory(intent.extras)

    override fun startActivity(intent: Intent?) {
        startActivityTimeMs = SystemClock.uptimeMillis()
        super.startActivity(intent)
    }

    override fun startActivity(intent: Intent?, options: Bundle?) {
        startActivityTimeMs = SystemClock.uptimeMillis()
        super.startActivity(intent, options)
    }

    override fun startActivityFromFragment(fragment: android.app.Fragment, intent: Intent?, requestCode: Int) {
        startActivityTimeMs = SystemClock.uptimeMillis()
        super.startActivityFromFragment(fragment, intent, requestCode)
    }

    override fun startActivityFromFragment(fragment: android.app.Fragment, intent: Intent?, requestCode: Int, options: Bundle?) {
        startActivityTimeMs = SystemClock.uptimeMillis()
        super.startActivityFromFragment(fragment, intent, requestCode, options)
    }

    override fun onStop() {
        super.onStop()
        startActivityTimeMs = 0
        BaseApplication.startActivityTimeMs = 0
    }
}