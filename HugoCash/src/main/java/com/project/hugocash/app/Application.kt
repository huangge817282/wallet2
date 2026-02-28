package com.project.hugocash.app

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import com.blankj.utilcode.util.ActivityUtils
import com.blankj.utilcode.util.GsonUtils
import com.didi.drouter.api.DRouter
import com.project.hugocash.bean.AuthEvent
import com.project.hugocash.bean.SignInResult
import com.project.lib.base.BaseApplication
import com.project.lib.net.PersistentCookieStore
import com.project.lib.util.CacheUtil
import com.project.lib.util.LocaleUtil
import com.project.lib.util.fixOrientation
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import org.greenrobot.eventbus.EventBus
import java.util.*


class Application : BaseApplication() {

    val supportLocale: Array<Locale?> = arrayOf(LocaleUtil.LOCALE_ENGLISH)

    companion object {
        @JvmStatic
        lateinit var instance: Application
            private set

        @JvmStatic
        lateinit var cookiesStore: PersistentCookieStore
            private set
    }

    fun getUser(): String? {
        return CacheUtil.decodeString("user_info")
    }

    fun setUser(user: String?) {
        if (user == null) {
            CacheUtil.remove("user_info")
        } else {
            CacheUtil.encode("user_info", user)
        }
    }


    override val appOkBuilder: OkHttpClient.Builder
        get() {
            val builder = super.appOkBuilder
            builder.cookieJar(object : CookieJar {
                override fun loadForRequest(url: HttpUrl): List<Cookie> {
                    return cookiesStore.cookies
                }

                override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
                    if (url.pathSegments.contains("ajaxSignIn")) cookies.forEach { cookiesStore.add(url, it) }
                }

            })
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
                if (Build.VERSION.SDK_INT == Build.VERSION_CODES.O || Build.VERSION.SDK_INT == Build.VERSION_CODES.O_MR1)
                    activity.fixOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
                else
                    activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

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