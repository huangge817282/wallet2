package com.project.lib.util;

import android.os.Build;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.annotation.IntDef;
import androidx.annotation.StringRes;

import com.blankj.utilcode.util.ToastUtils;
import com.project.lib.base.BaseApplication;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class ToastUtilsEx {

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({ToastAttitude.NONE, ToastAttitude.POSITIVE, ToastAttitude.NEGATIVE})
    public @interface ToastAttitude {
        int NONE = 0;
        int POSITIVE = 1;
        int NEGATIVE = -1;
    }

    private static Toast mToast;

    public static void showShort(@StringRes final int resId) {
        showShort(BaseApplication.instance.getString(resId));
    }

    public static void showShort(String content) {
        if (!TextUtils.isEmpty(content)) {
            showShort(content, ToastAttitude.NONE);
        }
    }

    public static void showShort(String content,@ToastAttitude int attitude) {
        if (BaseApplication.instance != null && !BaseApplication.instance.customToast(content, attitude)) {
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.Q) {
                if (mToast != null) mToast.cancel();
                mToast = Toast.makeText(BaseApplication.instance, content, Toast.LENGTH_SHORT);
                mToast.show();
            } else {
                ToastUtils.cancel();
                ToastUtils.showShort(content);
            }
        }
    }
}
