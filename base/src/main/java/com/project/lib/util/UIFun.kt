package com.project.lib.util

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Resources
import android.graphics.Bitmap
import android.hardware.Camera
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.webkit.WebView
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.ArrayRes
import androidx.annotation.ColorRes
import androidx.annotation.IdRes
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.forEach
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.project.lib.glide.GlideDisplay

//object UIFun {
fun Fragment.getColor(@ColorRes resId: Int): Int = ResourcesCompat.getColor(resources, resId, requireActivity().theme)

fun Activity.getColorCompat(@ColorRes resId: Int): Int = ResourcesCompat.getColor(resources, resId, theme)


fun Activity.hideKeyboard(v: View?) {
    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(if (v == null) window.decorView.windowToken else v.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
}

fun Activity.dp2px(value: Float) = DensityUtil.dp2px(resources, value)

fun Fragment.hideKeyboard(v: View?) {
    val imm = requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(if (v == null) requireActivity().window.decorView.windowToken else v.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
}

fun arrayId2Int(resources: Resources, @ArrayRes id: Int): IntArray {
    val it = resources.obtainTypedArray(id)
    val items = IntArray(it.length())
    for (i in 0 until it.length()) items[i] = it.getResourceId(i, 0)
    it.recycle()
    return items
}

fun fontCamId(): Int {
    for (i in 0..Camera.getNumberOfCameras()) {
        val info = Camera.CameraInfo()
        Camera.getCameraInfo(i, info);
        if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
            return i
        }
    }
    return -1
}

fun getSpannedText(fullTxt: String, txtSpansList: Map<String, List<Any>>): SpannableStringBuilder {
    return SpannableStringBuilder(fullTxt).apply {
        txtSpansList.forEach {
            val start = fullTxt.indexOf(it.key).coerceAtLeast(0)
            val end = start + it.key.length
            for (span in it.value) setSpan(span, fullTxt.indexOf(it.key).coerceAtLeast(0), end, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
        }

    }
}

fun ViewGroup.enableAll(enable: Boolean) {
    forEach {
        it.isEnabled = enable
        if (it is ViewGroup) it.enableAll(enable)
    }
}

fun View.addPaddingStart(pixel: Int) = setPaddingRelative(paddingStart + pixel, paddingTop, paddingEnd, paddingBottom)
fun View.addPaddingTop(pixel: Int) = setPaddingRelative(paddingStart, paddingTop + pixel, paddingEnd, paddingBottom)
fun View.addPaddingEnd(pixel: Int) = setPaddingRelative(paddingStart, paddingTop, paddingEnd + pixel, paddingBottom)
fun View.addPaddingBottom(pixel: Int) = setPaddingRelative(paddingStart, paddingTop, paddingEnd, paddingBottom + pixel)

fun FragmentActivity.addFragment(@IdRes frameLayoutId: Int, fragment: Fragment) {
    if (supportFragmentManager.fragments.contains(fragment)) return
    supportFragmentManager.beginTransaction().add(frameLayoutId, fragment).commit()
}

fun Fragment.addFragment(@IdRes frameLayoutId: Int, fragment: Fragment) {
    if (childFragmentManager.fragments.contains(fragment)) return
    childFragmentManager.beginTransaction().add(frameLayoutId, fragment).commit()
}

fun FragmentActivity.replaceFragment(@IdRes frameLayoutId: Int, fragment: Fragment) {
    if (supportFragmentManager.fragments.contains(fragment)) return
    supportFragmentManager.beginTransaction().replace(frameLayoutId, fragment).commit()
}

fun Fragment.replaceFragment(@IdRes frameLayoutId: Int, fragment: Fragment) {
    if (childFragmentManager.fragments.contains(fragment)) return
    childFragmentManager.beginTransaction().replace(frameLayoutId, fragment).commit()
}

fun Fragment.dp2px(value: Float) = DensityUtil.dp2px(resources, value)
fun View.dp2px(value: Float) = DensityUtil.dp2px(resources, value)

fun <VM : ViewModel> Fragment.genVM(clazz: Class<VM>, acHost: Boolean = false): VM = ViewModelProvider(if (acHost) requireActivity() else this)[clazz]

fun WebView.setLocalStorageItem(k: String, v: String?) {
    loadUrl("javascript: localStorage.setItem('$k', '${v ?: ""}');")
}

fun ImageView.load(url: String?) {
    GlideDisplay.loadImage(context, url, this)
}

fun ImageView.load(bitmap: Bitmap) {
    setImageBitmap(bitmap)
}

fun ViewGroup.setText(@IdRes id: Int, value: CharSequence?) {
    findViewById<TextView>(id).text = value
}

fun ViewGroup.setTextColorRes(@IdRes id: Int, @ColorRes colorRes: Int) {
    findViewById<TextView>(id).setTextColor(context.getColor(colorRes))
}

fun EditText.showSoftKeyboard() {
    requestFocus()
    (context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showSoftInput(this, 0)
}
//    @BindingAdapter("prefix")
//    fun TextView.setTextWithPrefix(prefix: String, txt: String) {
//        text = "$prefix$txt"
//    }
//
//    @BindingAdapter("prefix_text")
//    fun TextView.setTextWithPrefix(@StringRes prefixId: Int, @StringRes txtId: Int) {
//        setTextWithPrefix(resources.getString(prefixId), resources.getString(txtId))
//    }
//
//    @BindingAdapter("prefix_text")
//    fun TextView.setTextWithPrefix(@StringRes prefixId: Int, txt: String) {
//        setTextWithPrefix(resources.getString(prefixId), txt)
//    }
//
//    @BindingAdapter("prefix_text")
//    fun TextView.setTextWithPrefix(@StringRes prefix: String, txtId: Int) {
//        setTextWithPrefix(prefix, resources.getString(txtId))
//    }
//}


fun captureView(v: View): Bitmap? {
    // 获取屏幕
    return v.apply {
        isDrawingCacheEnabled = true
        buildDrawingCache()
    }.drawingCache
}

/**
 * orientation:  ActivityInfo.ScreenOrientation
 */
fun Activity.fixOrientation(orientation: Int): Boolean = kotlin.runCatching {
    Activity::class.java.getDeclaredField("mActivityInfo").apply {
        isAccessible = true
        (get(this@fixOrientation) as ActivityInfo).screenOrientation = orientation
        isAccessible = false
    }
    true
}.getOrDefault(false)