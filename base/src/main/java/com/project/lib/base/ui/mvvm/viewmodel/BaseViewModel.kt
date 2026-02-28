package com.project.lib.base.ui.mvvm.viewmodel

import android.app.Application
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import androidx.annotation.StringRes
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.project.lib.base.BaseApplication
import com.project.lib.base.ui.IBaseTransition
import com.project.lib.base.ui.mvvm.BaseLifecycleObserver
import com.project.lib.base.ui.mvvm.IntentEvent
import com.project.lib.helper.ActivityHelper
import com.project.lib.rx.RxBaseObserver
import com.project.lib.rx.RxHelper
import com.project.lib.rx.RxObserver
import com.project.lib.util.ToastUtilsEx
import com.project.lib.widget.EmptyStatus
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.core.ObservableOnSubscribe
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.disposables.Disposable
import org.greenrobot.eventbus.EventBus

abstract class BaseViewModel : ViewModel(), IBaseTransition {
    val application: Application = BaseApplication.instance ?: throw IllegalAccessException()

    protected open val mainHandler by lazy { Handler(Looper.getMainLooper()) }
    open val isRegisterEventBus = false
    open var showLoading = MutableLiveData<Boolean>()
    open var emptyStatus = MutableLiveData<Int>()
    open var emptyMsg = MutableLiveData<String>()
    open var fgEmptyMsg = MutableLiveData<String>()
    open var intentEvent = MutableLiveData<IntentEvent>()
    open var finishSignal = MutableLiveData<Intent>()

    open var lifecycleObserver = object : BaseLifecycleObserver() {
        override fun onCreate() = onOwnerCreated()
    }
    private val compositeDisposable = CompositeDisposable()

    @Volatile
    private var cleared = false

    open fun validate(target: MutableLiveData<String?>, @StringRes tipStrId: Int): Boolean = validate(target, getString(tipStrId))

    open fun validate(target: MutableLiveData<String?>, tip: String?): Boolean {
        return if (TextUtils.isEmpty(target.value)) {
            showToast(tip)
            false
        } else true
    }

    open fun validate(target: MutableLiveData<String>): Boolean = !TextUtils.isEmpty(target.value)

    fun <T> setValue(data: MutableLiveData<T>, value: T?) =
        if (Looper.myLooper() == Looper.getMainLooper()) data.setValue(value) else data.postValue(value)

    open fun showToast(@StringRes strId: Int) = showToast(getString(strId))

    open fun showToast(msg: String?) {
        mainHandler.post { ToastUtilsEx.showShort(msg, ToastUtilsEx.ToastAttitude.POSITIVE) }
    }

    open fun showToast(msg: String?, @ToastUtilsEx.ToastAttitude attitude: Int) {
        mainHandler.post { ToastUtilsEx.showShort(msg, attitude) }
    }

    open fun <T : Any> enqueue(observableSource: ObservableOnSubscribe<T>): Disposable? {
        return RxHelper.enqueue(observableSource, lifecycleObserver.owner);
    }

    open fun <T : Any> subscribe(observableSource: ObservableOnSubscribe<T>): Disposable? {
        return RxHelper.subscribe(Observable.create(observableSource), lifecycleObserver.owner)
    }

    open fun <T : Any> subscribe(observable: Observable<T>): Disposable? {
        return RxHelper.subscribe(observable, lifecycleObserver.owner)
    }

    open fun <T : Any> subscribe(observableSource: ObservableOnSubscribe<T>, observer: RxBaseObserver<T>) {
        RxHelper.subscribe(Observable.create(observableSource), lifecycleObserver.owner, observer)
    }

    open fun <T : Any> subscribe(observableSource: ObservableOnSubscribe<T>, transition: IBaseTransition = this, success: (T) -> Unit) {
        RxHelper.subscribe(Observable.create(observableSource), lifecycleObserver.owner, object : RxObserver<T>(transition) {
            override fun onNext(t: T) {
                super.onNext(t)
                success(t)
            }

            override fun onFinish() = Unit

        })
    }

    open fun <T : Any> subscribe(observable: Observable<T>, observer: RxBaseObserver<T>) {
        RxHelper.subscribe(observable, lifecycleObserver.owner, observer)
    }

    open fun poll(period: Long, total: Long, listener: RxBaseObserver<Long?>?) {
        RxHelper.poll(period, total, lifecycleObserver.owner, listener)
    }

    open fun countdown(seconds: Long, ticktockListener: RxObserver<Long>) {
        RxHelper.countdownTimer(seconds, lifecycleObserver.owner, ticktockListener)
    }

    open fun activateSecondsTimer(ticktockListener: RxBaseObserver<Long>, owner: LifecycleOwner? = null) {
        val runnable = Runnable { RxHelper.secondsTimer(owner ?: lifecycleObserver.owner, ticktockListener) }
        if (Looper.myLooper() == Looper.getMainLooper()) runnable.run() else mainHandler.post(runnable)
    }

    open fun activateSecondsTimerAnywhere(ticktockListener: RxBaseObserver<Long>) {
        val runnable = Runnable {
            if (cleared) {
                return@Runnable
            }
            RxHelper.secondsTimer(null, ticktockListener)
            compositeDisposable.add(ticktockListener.disposable)
        }
        if (Looper.myLooper() == Looper.getMainLooper()) runnable.run() else mainHandler.post(runnable)
    }

    protected open fun onOwnerCreated() = Unit

    override fun onCleared() {
        super.onCleared()
        cleared = true
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        compositeDisposable.clear()
    }

    override fun showLoadingLayout() = setValue(emptyStatus, EmptyStatus.STATUS_LOADING)

    override fun hideLoadingLayout() = setValue(emptyStatus, EmptyStatus.STATUS_HIDE)

    override fun showNetError() = setValue(emptyStatus, EmptyStatus.STATUS_NO_NET)

    override fun showNotData(@StringRes strId: Int) {
        setValue(emptyStatus, EmptyStatus.STATUS_NO_DATA)
        setValue(emptyMsg, getString(strId))
    }

    override fun showRequestFailed() = setValue(emptyStatus, EmptyStatus.STATUS_REQUEST_FAILED)

    override fun showFunctionDeveloping() = setValue(emptyStatus, EmptyStatus.STATUS_NO_DY_DATA)

    override fun showLoadingDialog() = setValue(showLoading, true)

    override fun dismissLoadingDialog() = setValue(showLoading, false)

    open fun onRetry() {}

    open fun getString(@StringRes strId: Int): String = BaseApplication.instance?.getString(strId) ?: ""

    open fun getString(@StringRes strId: Int, vararg formatArgs: Any?): String = BaseApplication.instance?.getString(strId, *formatArgs) ?: ""

    open fun startActivity(intent: Intent) {
        startActivity(intent, ActivityHelper.REQUEST_CODE_INVALIDATE)
    }

    open fun startActivity(intent: Intent, requestCode: Int) {
        setValue(intentEvent, IntentEvent(intent, requestCode))
    }

    open fun finish() {
        finish(null)
    }

    open fun finish(intent: Intent?) {
        setValue(finishSignal, intent)
    }
}