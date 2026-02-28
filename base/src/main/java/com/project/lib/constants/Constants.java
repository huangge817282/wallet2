package com.project.lib.constants;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public interface Constants {

    //在发布正式环境的时候需要修改为false
    boolean DEBUG = true;

    /**
     * 原RxHelper中的 status
     */
    @Retention(RetentionPolicy.RUNTIME)
    @IntDef({LoadingType.DIALOG, LoadingType.LAYOUT, LoadingType.NOT_SHOW_ANY})
    @interface LoadingType {
        int DIALOG = 1;
        int LAYOUT = 2;
        int NOT_SHOW_ANY = 3;
    }

}
