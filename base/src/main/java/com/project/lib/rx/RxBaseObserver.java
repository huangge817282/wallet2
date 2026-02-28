package com.project.lib.rx;

import org.jetbrains.annotations.NotNull;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;

public abstract class RxBaseObserver<T> implements Observer<T> {
    protected Disposable disposable;
    @Override
    public void onSubscribe(@NotNull Disposable disposable) {
        this.disposable = disposable;
    }

    @Override
    public void onComplete() {

    }

    @Override
    public void onError(@NonNull Throwable e) {
        e.printStackTrace();
    }

    public void dispose(){
        if(disposable != null && !disposable.isDisposed()){
            disposable.dispose();
        }
    }

    public Disposable getDisposable() {
        return disposable;
    }
}
