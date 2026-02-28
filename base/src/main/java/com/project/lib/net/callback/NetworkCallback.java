package com.project.lib.net.callback;


import androidx.annotation.NonNull;

import com.blankj.utilcode.util.NetworkUtils;
import com.project.lib.R;
import com.project.lib.base.BaseApplication;
import com.project.lib.base.ui.IBaseTransition;
import com.project.lib.constants.Constants;
import com.project.lib.net.exception.ApiException;
import com.project.lib.net.exception.ExceptionEngine;
import com.project.lib.rx.RxBaseObserver;

import org.jetbrains.annotations.NotNull;

import io.reactivex.rxjava3.disposables.Disposable;


public abstract class NetworkCallback<T> extends RxBaseObserver<T> {

    protected IBaseTransition transition;
    protected int status;

    public NetworkCallback() {
        this(Constants.LoadingType.DIALOG);
    }

    public NetworkCallback(int status) {
        this(null, status);
    }

    public NetworkCallback(IBaseTransition transition) {
        this(transition, Constants.LoadingType.DIALOG);
    }

    public NetworkCallback(IBaseTransition transition, int status) {
        this.transition = transition;
        this.status = status;
    }

    @Override
    public void onSubscribe(@NonNull Disposable d) {
        super.onSubscribe(d);
        if (!NetworkUtils.isConnected()) {
            onNetworkDisconnected();
            d.dispose();
        } else {
            onStart(d);
        }
    }

    @Override
    public final void onNext(@NotNull T t) {
        onResponse(t);
    }

    /**
     * 主要把返回的throwable转成exception返回给用户
     *
     * @param e
     */
    @Override
    public void onError(@NotNull Throwable e) {
        if (e instanceof ApiException) {
            onError((ApiException) e);
        } else {
            ApiException ex = new ApiException(e, ExceptionEngine.UN_KNOWN_ERROR);
            ex.setMsg(BaseApplication.instance.getString(R.string.unknown_error));
            onError(ex);
        }
    }

    protected abstract void onStart(Disposable d);

    protected abstract void onError(ApiException e);

    protected abstract void onResponse(T bean);

    protected abstract void onNetworkDisconnected();
}
