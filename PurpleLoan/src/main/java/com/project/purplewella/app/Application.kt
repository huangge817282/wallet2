package com.project.purplewella.app

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import com.blankj.utilcode.util.ActivityUtils
import com.blankj.utilcode.util.ProcessUtils
import com.didi.drouter.api.DRouter
import com.mixpanel.android.mpmetrics.MixpanelAPI
import com.project.lib.base.BaseApplication
import com.project.lib.net.PersistentCookieStore
import com.project.lib.util.CacheUtil
import com.project.lib.util.LocaleUtil
import com.project.lib.util.fixOrientation
import com.project.purplewella.BuildConfig
import com.project.purplewella.bean.LanguageOption
import com.project.purplewella.event.AuthEvent
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import org.greenrobot.eventbus.EventBus
import org.json.JSONObject
import java.util.*


class Application : BaseApplication() {

    lateinit var mp: MixpanelAPI

    val supportLang = listOf(
        LanguageOption(LocaleUtil.LOCALE_ES_SPANISH, "Español", 0),
        LanguageOption(LocaleUtil.LOCALE_ENGLISH, "English", 1),
//        LanguageOption(LocaleUtil.LOCAL_HI_INDIAN, "भारत", 1),
//        LanguageOption(LocaleUtil.LOCALE_TL_TAGALOG, "Tagalog", 0)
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

                activity.recreate()
            }
        } catch (e: ClassNotFoundException) {
            e.printStackTrace()
        }
    }


    //    fun getUser(): SignInResult? {
    fun getUser(): String? {
        return CacheUtil.decodeString("user_info")
    }

    //    fun setUser(user: SignInResult?) {
    fun setUser(user: String?) {
        if (user == null) {
            CacheUtil.remove("user_info")
        } else {
            CacheUtil.encode("user_info", user)
        }
    }

    fun setLoanAmount(loanAmount: String?) {
        if (loanAmount == null) {
            CacheUtil.remove("expected_loan_amount")
        } else {
            CacheUtil.encode("expected_loan_amount", loanAmount)
        }
    }

    fun getLoanAmount(): String? {
        return CacheUtil.decodeString("expected_loan_amount")
    }

    var payTarget: String? = null

    //    val cookiesTemp = mutableMapOf<String, List<Cookie>>()
    override val appOkBuilder: OkHttpClient.Builder
        get() {
            val builder = super.appOkBuilder
            builder.cookieJar(object : CookieJar {
                override fun loadForRequest(url: HttpUrl): List<Cookie> {
                    mp.track("OkHttp-请求体", JSONObject().apply {
                        put("Request", url)
                        put("Response-cookies", cookiesStore.cookies)
                        put("登录账号", getUser())
                    })
                    return cookiesStore.cookies
//                    return cookiesTemp[url.host] ?: emptyList()
                }

                override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
//                    if (url.pathSegments.contains("ajaxSignIn")) cookiesTemp[url.host] = cookies
                    if (url.pathSegments.contains("ajaxSignIn")) cookies.forEach {
                        cookiesStore.add(
                            url,
                            it
                        )
                    }

                    mp.track("OkHttp-返回数据", JSONObject().apply {
                        put("Response", url)
                        put("Response-cookies", cookies)
                        put("Response-cookiesStore", cookiesStore)
                        put("登录账号", getUser())
                    })

                }

            })

            return builder
        }

    override fun onCreate() {
        super.onCreate()
        instance = this
        cookiesStore = PersistentCookieStore(this)
        DRouter.init(this)
        mp = MixpanelAPI.getInstance(this, "56abc0a8b17ddb3b9a4941fc7dd68cbb", true)
        mp.identify("B9哥伦比亚", true)
        mp.people.set("name", "ZhiMa")
        mp.people.set("email", "fedorokeli@gmail.com")
        mp.people.set("guojia", BuildConfig.PHONECODE)

        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            // 记录崩溃日志到 Mixpanel
            val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val runningTaskInfo = activityManager.getRunningTasks(1)
            val topActivity = runningTaskInfo[0].topActivity
            val topActivityClassName = topActivity?.className
            mp.track("App Crashed", JSONObject().apply {
                put("activity",topActivityClassName)
                put("thread", thread.name)
                put("exception", throwable.toString())
            })
        }

        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            @SuppressLint("SourceLockedOrientationActivity")
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                if (Build.VERSION.SDK_INT == Build.VERSION_CODES.O || Build.VERSION.SDK_INT == Build.VERSION_CODES.O_MR1) activity.fixOrientation(
                    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                )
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

        EventBus.getDefault().post(AuthEvent(false))
    }


    override fun customToast(msg: String, attitude: Int): Boolean {
        ActivityUtils.getTopActivity().toast(msg)
        return true
    }

}