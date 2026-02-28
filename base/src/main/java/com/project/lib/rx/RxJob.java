package com.project.lib.rx;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.ObservableEmitter;
import io.reactivex.rxjava3.core.ObservableOnSubscribe;

public abstract class RxJob<T> implements ObservableOnSubscribe<T> {
    ObservableEmitter<T> emitter;

    @Override
    public void subscribe(@NonNull ObservableEmitter<T> emitter) {
        this.emitter = emitter;
        try {
            onWork();
        } catch (Exception e) {
            e.printStackTrace();
            onError(e);
        }
        emitter.onComplete();
    }

    abstract public void onWork() throws Exception;

    protected void onError(Throwable throwable) {
        emitter.onError(throwable);
    }

    protected void onNext(@NonNull T value) {
        emitter.onNext(value);
    }
}
