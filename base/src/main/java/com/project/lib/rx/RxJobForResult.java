package com.project.lib.rx;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.ObservableEmitter;
import io.reactivex.rxjava3.core.ObservableOnSubscribe;

public abstract class RxJobForResult<T> implements ObservableOnSubscribe<T> {
    ObservableEmitter<T> emitter;

    @Override
    public void subscribe(@NonNull ObservableEmitter<T> emitter) throws Exception {
        this.emitter = emitter;
        T result = onWork();
        if(result != null) {
            emitter.onNext(result);
        }
        emitter.onComplete();
    }

    protected void onError(Throwable throwable) {
        emitter.onError(throwable);
    }

    abstract public T onWork() throws Exception;
}
