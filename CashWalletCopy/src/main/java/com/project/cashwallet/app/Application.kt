package com.project.cashwallet.app

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import com.blankj.utilcode.util.ActivityUtils
import com.blankj.utilcode.util.GsonUtils
import com.blankj.utilcode.util.ProcessUtils
import com.didi.drouter.api.DRouter
import com.project.cashwallet.R
import com.project.cashwallet.bean.AuthEvent
import com.project.cashwallet.bean.LanguageOption
import com.project.cashwallet.bean.SignInResult
import com.project.cashwallet.ui.SelLangActivity
import com.project.lib.base.BaseApplication
import com.project.lib.net.PersistentCookieStore
import com.project.lib.util.CacheUtil
import com.project.lib.util.LocaleUtil
import com.project.lib.util.SimpleLog.logcatD
import com.project.lib.util.fixOrientation
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import org.greenrobot.eventbus.EventBus
import java.util.*


class Application : BaseApplication() {


    val supportLang = listOf(
//        LanguageOption(LocaleUtil.LOCALE_ENGLISH, "English", R.mipmap.ic_lang_en),
        LanguageOption(LocaleUtil.LOCALE_ES_SPANISH, "Español", 0),
//        LanguageOption(LocaleUtil.LOCAL_HI_INDIAN, "भारत गणराज्य", R.mipmap.ic_lang_hi_indian),
    )

    companion object {
        @JvmStatic
        lateinit var instance: Application
            private set

        @JvmStatic
        lateinit var cookiesStore: PersistentCookieStore
            private set
    }

    override var defaultLang: String?
        get() = LocaleUtil.getLanguage(this)
        set(value) {
            super.defaultLang = value
            if (ProcessUtils.isMainProcess()) {
                changeAct()
            } else {
                val config = resources.configuration
                config.setLocale(LocaleUtil.getAppLocal(this))
                resources.updateConfiguration(config, resources.displayMetrics)
            }
        }

    private fun changeAct() {
        try {
            ActivityUtils.getActivityList().forEach { activity ->
                Log.d("activityname", "changeAct: activity name = "+activity.localClassName)
                 activity.recreate()
            }
        } catch (e: ClassNotFoundException) {
            e.printStackTrace()
        }
    }
//    fun getCookie(): List<Cookie>? {
//        return CacheUtil.mmkv().decodeBytes(KEY_COOKIE)?.let { ObjectUtil.toObject(it) }
//    }
//
//    fun setCookie(cookie: List<Cookie>?) {
//        if (cookie != null) {
//            CacheUtil.mmkv().encode(KEY_COOKIE, ObjectUtil.toByteArray(cookie))
//        } else {
//            CacheUtil.remove(KEY_COOKIE)
//        }
//    }

    //    fun getUser(): SignInResult? {
    fun getUser(): String? {
        return CacheUtil.decodeString("user_info")
//        return GsonUtils.fromJson(CacheUtil.decodeString("user_info"), SignInResult::class.java)
    }

    //    fun setUser(user: SignInResult?) {
    fun setUser(user: String?) {
        if (user == null) {
            CacheUtil.remove("user_info")
        } else {
            CacheUtil.encode("user_info", user)
        }
    }

    //    val cookiesTemp = mutableMapOf<String, List<Cookie>>()
    override val appOkBuilder: OkHttpClient.Builder
        get() {
            val builder = super.appOkBuilder
            builder.cookieJar(object : CookieJar {
                override fun loadForRequest(url: HttpUrl): List<Cookie> {
                    return cookiesStore.cookies
//                    return cookiesTemp[url.host] ?: emptyList()
                }

                override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
//                    if (url.pathSegments.contains("ajaxSignIn")) cookiesTemp[url.host] = cookies
                    if (url.pathSegments.contains("ajaxSignIn")) cookies.forEach { cookiesStore.add(url, it) }
                }

            })
//            builder.addInterceptor(Interceptor { chain: Interceptor.Chain ->
//                val request = chain.request()
//                val requestBuilder = request.newBuilder()
//                requestBuilder.url(request.url.newBuilder().build())
//                    .method(request.method, request.body)
//                getToken()?.apply {
//                    if (isNullOrBlank()) return@apply
//                    requestBuilder.addHeader("token", this)
//                }
//                chain.proceed(requestBuilder.build())
//            })
            return builder
        }

    override fun onCreate() {
        super.onCreate()
        instance = this
        cookiesStore = PersistentCookieStore(this)
        DRouter.init(this)
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            @SuppressLint("SourceLockedOrientationActivity")
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                if (Build.VERSION.SDK_INT == Build.VERSION_CODES.O || Build.VERSION.SDK_INT == Build.VERSION_CODES.O_MR1) activity.fixOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
                else activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }

            override fun onActivityStarted(activity: Activity) {
            }

            override fun onActivityResumed(activity: Activity) {
            }

            override fun onActivityPaused(activity: Activity) {
            }

            override fun onActivityStopped(activity: Activity) {
            }

            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {
            }

            override fun onActivityDestroyed(activity: Activity) {
            }

        })
    }

    fun logout() {
        setUser(null)
        cookiesStore.removeAll()
//        cookiesTemp.clear()


//        setToken(null)
//        setUser(null)
        EventBus.getDefault().post(AuthEvent(false))
    }

//    fun checkAuth(ctx: Context?, goOn: () -> Unit) {
//        if (!instance.getToken().isNullOrBlank()) goOn() else AppRouter.auth(ctx ?: this)
//    }


    override fun customToast(msg: String, attitude: Int): Boolean {
        ActivityUtils.getTopActivity().toast(msg)
        return true
    }
}