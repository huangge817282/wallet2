package com.project.lib.widget;

import android.app.Dialog;
import android.content.Context;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.github.ybq.android.spinkit.SpinKitView;
import com.project.lib.R;


/**
 * Created by zjz on 2018/3/13.
 */

public class LoadingDialog extends Dialog {
    TextView tvLoading;

    public LoadingDialog(@NonNull Context context) {
        this(context, R.style.Theme_dialog);
    }

    public LoadingDialog(@NonNull Context context, int themeResId) {
        this(context, themeResId, true);
    }

    public LoadingDialog(@NonNull Context context, int themeResId, boolean cancelable) {
        super(context, themeResId);
        init(cancelable);
    }


    private void init(boolean cancelable) {
        this.setCanceledOnTouchOutside(cancelable);
        this.setCancelable(cancelable);
        setContentView(R.layout.layout_dialog);
        tvLoading = findViewById(R.id.loading_txt);
    }

    public void setText(@StringRes int resId) {
        tvLoading.setText(resId);
    }

    public void setText(String content) {
        tvLoading.setText(content);
    }

}
