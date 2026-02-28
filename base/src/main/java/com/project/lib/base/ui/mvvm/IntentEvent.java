package com.project.lib.base.ui.mvvm;

import android.content.Intent;

import com.project.lib.helper.ActivityHelper;

public class IntentEvent {
    public Intent intent;
    public int code = ActivityHelper.REQUEST_CODE_INVALIDATE;

    public IntentEvent(Intent intent) {
        this.intent = intent;
    }

    public IntentEvent(Intent intent, int code) {
        this.intent = intent;
        this.code = code;
    }
}
