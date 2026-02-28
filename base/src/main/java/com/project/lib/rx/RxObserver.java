package com.project.lib.rx;


import com.project.lib.base.ui.IBaseTransition;
import com.project.lib.constants.Constants;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.disposables.Disposable;

abstract public class RxObserver<T> extends RxBaseObserver<T> {
    protected IBaseTransition transition;
    protected int status;

    public RxObserver() {
        this(Constants.LoadingType.DIALOG);
    }

    public RxObserver(int status) {
        this(null, status);
    }

    public RxObserver(IBaseTransition transition) {
        this(transition, Constants.LoadingType.DIALOG);
    }

    public RxObserver(IBaseTransition transition, int status) {
        this.transition = transition;
        this.status = status;
    }

    @Override
    public void onSubscribe(Disposable disposable) {
        super.onSubscribe(disposable);
        if (showLoading()) {
            if (status == Constants.LoadingType.LAYOUT) {
                transition.showLoadingLayout();
            } else if (status == Constants.LoadingType.DIALOG) {
                transition.showLoadingDialog();
            }
        }
    }

    protected boolean showLoading() {
        return transition != null && (status == Constants.LoadingType.DIALOG || status == Constants.LoadingType.LAYOUT);
    }

    @Override
    public void onComplete() {
        super.onComplete();
        closeLoading();
        onFinish();
    }

    @Override
    public void onError(Throwable e) {
        super.onError(e);
        closeLoading();
    }

    private void closeLoading() {
        if (showLoading()) {
            if (status == Constants.LoadingType.LAYOUT) {
                transition.hideLoadingLayout();
            } else if (status == Constants.LoadingType.DIALOG) {
                transition.dismissLoadingDialog();
            }
        }
    }

    @Override
    public void onNext(@NonNull T t) {

    }

    public abstract void onFinish();
}
