package com.project.lib.net.handler;


import com.project.lib.net.exception.ExceptionEngine;
import com.project.lib.util.SimpleLog;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.functions.Function;

public class ErrorHandlerFunction<T> implements Function<Throwable, Observable<T>> {
    @Override
    public Observable<T> apply(@NonNull Throwable throwable) {
        //打印具体错误
        SimpleLog.e("RX Error:" + throwable);
        return Observable.error(ExceptionEngine.handleException(throwable));
    }
}
