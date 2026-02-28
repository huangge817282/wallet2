package com.project.lib.base

import android.app.Application
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.os.SystemClock
import androidx.multidex.MultiDex
import com.blankj.utilcode.util.GsonUtils
import com.blankj.utilcode.util.ObjectUtils
import com.blankj.utilcode.util.Utils
import com.google.gson.GsonBuilder
import com.project.lib.helper.CacheHelper
import com.project.lib.net.BaseNetwork
import com.project.lib.util.LocaleUtil
import com.project.lib.util.ToastUtilsEx
import com.tencent.mmkv.MMKV
import io.reactivex.rxjava3.plugins.RxJavaPlugins
import me.jessyan.autosize.AutoSize
import me.jessyan.autosize.AutoSizeConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.*

abstract class BaseApplication : Application() {
    val okHttpClient by lazy { appOkBuilder.build() }
    protected open val appOkBuilder: OkHttpClient.Builder by lazy { BaseNetwork.getDefaultOkHttpBuilder().addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)) }

    open val fileFolderName = "CashWallet"


//    abstract val supportLocale: Array<Locale>?

    companion object {
        @JvmField
        var instance: BaseApplication? = null
        var startActivityTimeMs = 0L
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        MMKV.initialize(this)
        MultiDex.install(this)
        Utils.init(this)
        GsonUtils.setGsonDelegate(GsonBuilder().disableHtmlEscaping().registerTypeAdapterFactory(GsonMapTypeAdapter.FACTORY).create())
        RxJavaPlugins.setErrorHandler { obj: Throwable -> obj.printStackTrace() }

        /**
         * 以下是 AndroidAutoSize 可以自定义的参数, {@link AutoSizeConfig} 的每个方法的注释都写的很详细
         * 使用前请一定记得跳进源码，查看方法的注释, 下面的注释只是简单描述!!!
         */
        /**
         * 以下是 AndroidAutoSize 可以自定义的参数, [AutoSizeConfig] 的每个方法的注释都写的很详细
         * 使用前请一定记得跳进源码，查看方法的注释, 下面的注释只是简单描述!!!
         */
        AutoSize.checkAndInit(this);
//        AutoSizeConfig.getInstance() //是否让框架支持自定义 Fragment 的适配参数, 由于这个需求是比较少见的, 所以须要使用者手动开启
//            //如果没有这个需求建议不开启
//            .setCustomFragment(true).onAdaptListener = object : onAdaptListener {
//            override fun onAdaptBefore(target: Any, activity: Activity?) {
//                //使用以下代码, 可以解决横竖屏切换时的屏幕适配问题
//                //使用以下代码, 可支持 Android 的分屏或缩放模式, 但前提是在分屏或缩放模式下当用户改变您 App 的窗口大小时
//                //系统会重绘当前的页面, 经测试在某些机型, 某些情况下系统不会主动重绘当前页面, 所以这时您需要自行重绘当前页面
//                //ScreenUtils.getScreenSize(activity) 的参数一定要不要传 Application!!!
//                //                        AutoSizeConfig.getInstance().setScreenWidth(ScreenUtils.getScreenSize(activity)[0]);
//                //                        AutoSizeConfig.getInstance().setScreenHeight(ScreenUtils.getScreenSize(activity)[1]);
//                AutoSizeLog.d(java.lang.String.format(Locale.ENGLISH, "%s onAdaptBefore!", target.javaClass.name))
//            }
//
//            override fun onAdaptAfter(target: Any, activity: Activity?) {
//                AutoSizeLog.d(java.lang.String.format(Locale.ENGLISH, "%s onAdaptAfter!", target.javaClass.name))
//            }
//        } //是否打印 AutoSize 的内部日志, 默认为 true, 如果您不想 AutoSize 打印日志, 则请设置为 false
//        //                .setLog(false)
//        //是否使用设备的实际尺寸做适配, 默认为 false, 如果设置为 false, 在以屏幕高度为基准进行适配时
//        //AutoSize 会将屏幕总高度减去状态栏高度来做适配
//        //设置为 true 则使用设备的实际屏幕高度, 不会减去状态栏高度
//        //在全面屏或刘海屏幕设备中, 获取到的屏幕高度可能不包含状态栏高度, 所以在全面屏设备中不需要减去状态栏高度，所以可以 setUseDeviceSize(true)
//        //                .setUseDeviceSize(true)
//        //是否全局按照宽度进行等比例适配, 默认为 true, 如果设置为 false, AutoSize 会全局按照高度进行适配
//        //                .setBaseOnWidth(false)
//        //设置屏幕适配逻辑策略类, 一般不用设置, 使用框架默认的就好
//        //                .setAutoAdaptStrategy(new AutoAdaptStrategy())

    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        LocaleUtil.getUserLocale().apply { if (ObjectUtils.isNotEmpty(this)) LocaleUtil.updateLocale(this@BaseApplication, this) }

    }

    open var defaultLang: String?
        get() = LocaleUtil.getLanguage(this)
        set(value) {
            if (defaultLang == value) return
            CacheHelper.setPlatformLanguage(value)
        }


    override fun startActivity(intent: Intent?) {
        startActivityTimeMs = SystemClock.uptimeMillis()
        super.startActivity(intent)
    }

    override fun startActivity(intent: Intent?, options: Bundle?) {
        startActivityTimeMs = SystemClock.uptimeMillis()
        super.startActivity(intent, options)
    }


    open fun customToast(msg: String,  @ToastUtilsEx.ToastAttitude attitude: Int): Boolean = false
}