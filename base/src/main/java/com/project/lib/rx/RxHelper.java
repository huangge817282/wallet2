package com.project.lib.rx;

import android.os.Looper;

import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;

import com.project.lib.net.handler.ErrorHandlerFunction;
import com.project.lib.util.SimpleLog;

import java.util.concurrent.TimeUnit;

import autodispose2.AutoDispose;
import autodispose2.AutoDisposeConverter;
import autodispose2.androidx.lifecycle.AndroidLifecycleScopeProvider;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableOnSubscribe;
import io.reactivex.rxjava3.core.ObservableTransformer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;


/**
 * RxJava 帮助类
 */
public final class RxHelper {

    private RxHelper() {
        throw new AssertionError();
    }

    public static void poll(long period, long total, RxBaseObserver<Long> listener) {
        poll(period, total, null, listener);
    }

    /**
     * @param period 回调间隔 ms
     * @param total  目标值
     */
    public static void poll(long period, long total, LifecycleOwner lifecycleOwner, RxBaseObserver<Long> listener) {
        subscribe(Observable.interval(period, TimeUnit.MILLISECONDS).take(total / period).map(count -> {
            SimpleLog.d(period * count + "");
            return period * count;
        }), lifecycleOwner, listener);
    }

    public static void countdownTimer(long seconds, LifecycleOwner lifecycleOwner, RxBaseObserver<Long> listener) {
        subscribe(getCountdownObservable(1, seconds), lifecycleOwner, listener);
    }

    public static void countdown(long delayMilliSeconds, boolean observeOnMain, LifecycleOwner lifecycleOwner, RxBaseObserver<Long> listener) {
        if (shouldBindingLifecycle(lifecycleOwner)) {
            getCountDownObservable(delayMilliSeconds, observeOnMain).to(autoDispose(lifecycleOwner)).subscribe(listener);
        } else {
            getCountDownObservable(delayMilliSeconds, observeOnMain).subscribe(listener);
        }
    }

    public static void secondsTimer(LifecycleOwner lifecycleOwner, RxBaseObserver<Long> listener) {
        intervalTimer(1, true, lifecycleOwner, listener);
    }

    public static void intervalTimer(int period, boolean observeOnMain, LifecycleOwner lifecycleOwner, @NonNull RxBaseObserver<Long> listener) {
        if (shouldBindingLifecycle(lifecycleOwner)) {
            getIntervalObservable(period, observeOnMain).to(autoDispose(lifecycleOwner)).subscribe(listener);
        } else {
            getIntervalObservable(period, observeOnMain).subscribe(listener);
        }
    }


    public static <T> Observable<T> getTransformedObservable(Observable<T> observable) {
        return observable.compose(commonTransform());
    }

    public static Observable<Long> getIntervalObservable(long period) {
        return getIntervalObservable(period, true);
    }

    public static Observable<Long> getIntervalObservable(long period, boolean observeOnMain) {
        Observable<Long> observable = Observable.interval(period, TimeUnit.SECONDS);
        if (observeOnMain) {
            return getTransformedObservable(observable);
        }
        return observable.compose(schedulerTransform(Schedulers.io()));
    }

    public static Observable<Long> getCountdownObservable(long period, long total) {
        final long countTime = Math.max(0, total);
        return getIntervalObservable(period)
                .map(increaseTime -> countTime - increaseTime)
                .take(countTime + 1);
    }

    public static Observable<Long> getCountDownObservable(long delay, boolean observeOnMain) {
        Observable<Long> observable = Observable.timer(delay, TimeUnit.MILLISECONDS);
        if (observeOnMain) {
            return getTransformedObservable(observable);
        }
        return observable.compose(schedulerTransform(Schedulers.io()));
    }

    public static boolean shouldBindingLifecycle(LifecycleOwner lifecycleOwner) {
        return Looper.myLooper() == Looper.getMainLooper() && lifecycleOwner != null;
    }

    public static <T> Disposable enqueue(@NonNull ObservableOnSubscribe<T> observableSource, LifecycleOwner lifecycleOwner) {
        if (shouldBindingLifecycle(lifecycleOwner)) {
            return Observable.create(observableSource).compose(schedulerTransform(Schedulers.single(), AndroidSchedulers.mainThread())).to(autoDispose(lifecycleOwner)).subscribe();
        } else {
            return Observable.create(observableSource).compose(schedulerTransform(Schedulers.single(), AndroidSchedulers.mainThread())).subscribe();
        }
    }

    public static <T> void enqueue(@NonNull ObservableOnSubscribe<T> observableSource, LifecycleOwner lifecycleOwner, @NonNull final RxBaseObserver<T> listener) {
        if (shouldBindingLifecycle(lifecycleOwner)) {
            Observable.create(observableSource).compose(schedulerTransform(Schedulers.single(), AndroidSchedulers.mainThread())).to(autoDispose(lifecycleOwner)).subscribe(listener);
        } else {
            Observable.create(observableSource).compose(schedulerTransform(Schedulers.single(), AndroidSchedulers.mainThread())).subscribe(listener);
        }
    }

    public static <T> Disposable subscribe(ObservableOnSubscribe<T> observable) {
        return subscribe(Observable.create(observable));
    }

    public static <T> Disposable subscribe(ObservableOnSubscribe<T> observable, LifecycleOwner lifecycleOwner) {
        return subscribe(Observable.create(observable), lifecycleOwner);
    }

    public static <T> void subscribe(ObservableOnSubscribe<T> observable, @NonNull final RxBaseObserver<T> listener) {
        subscribe(Observable.create(observable), listener);
    }

    public static <T> void subscribe(ObservableOnSubscribe<T> observable, LifecycleOwner lifecycleOwner, @NonNull final RxBaseObserver<T> listener) {
        subscribe(Observable.create(observable), lifecycleOwner, listener);
    }

    public static <T> Disposable subscribe(Observable<T> observable) {
        return getTransformedObservable(observable).subscribe();
    }

    public static <T> Disposable subscribe(@NonNull Observable<T> observable, LifecycleOwner lifecycleOwner) {
        return shouldBindingLifecycle(lifecycleOwner) ? getTransformedObservable(observable).to(autoDispose(lifecycleOwner)).subscribe() :
                subscribe(observable);
    }

    public static <T> void subscribe(Observable<T> observable, @NonNull final RxBaseObserver<T> listener) {
        getTransformedObservable(observable).subscribe(listener);
    }

    public static <T> void subscribe(@NonNull Observable<T> observable, LifecycleOwner lifecycleOwner, @NonNull final RxBaseObserver<T> listener) {
        if (shouldBindingLifecycle(lifecycleOwner)) {
            getTransformedObservable(observable).to(autoDispose(lifecycleOwner)).subscribe(listener);
        } else {
            getTransformedObservable(observable).subscribe(listener);
        }
    }

//    /**
//     * 用于连续两个请求的情况
//     */
//
//    public static <T1, T2> void subscribeContinuity(Observable<T1> observable, Function<T1, Observable<T2>> function, LifecycleOwner lifecycleOwner,
//                                                    final RxBaseObserver<T2> listener) {
//        getTransformedObservable(observable.flatMap(function)).to(autoDispose(lifecycleOwner)).subscribe(listener);
//    }

    public static <T> AutoDisposeConverter<T> autoDispose(LifecycleOwner lifecycleOwner) {
        return AutoDispose.autoDisposable(AndroidLifecycleScopeProvider.from(lifecycleOwner, Lifecycle.Event.ON_DESTROY));
    }

    /**
     * 一般通用线程调度处理， 暂时只实现IO类操作，后续若有其他类型的耗时操作考虑在此函数中用标识区分统一处理
     *
     * @param <T>
     * @return
     */
    public static <T> ObservableTransformer<T, T> commonTransform() {
        return schedulerTransform(Schedulers.io(), AndroidSchedulers.mainThread());
    }

    public static <T> ObservableTransformer<T, T> schedulerTransform(Scheduler observeScheduler) {
        return schedulerTransform(null, observeScheduler);
    }

    public static <T> ObservableTransformer<T, T> schedulerTransform(Scheduler subscribeScheduler, Scheduler observeScheduler) {
        return upstream -> {
            Observable<T> downstream = upstream.onErrorResumeNext(new ErrorHandlerFunction<>());
            if (subscribeScheduler != null) {
                downstream = downstream.subscribeOn(subscribeScheduler);
            }
            return downstream.observeOn(observeScheduler);
        };
    }
}
