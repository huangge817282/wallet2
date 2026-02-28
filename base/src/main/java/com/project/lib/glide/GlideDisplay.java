package com.project.lib.glide;

import android.content.Context;
import android.net.Uri;
import android.util.ArrayMap;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;

import com.bumptech.glide.Priority;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.project.lib.R;
import com.project.lib.util.DensityUtil;

import java.io.File;


/**
 * Created by zjz on 2018/2/12.
 */

public class GlideDisplay {

    public static void setupPlaceHolderId(@DrawableRes int resId){
        options.placeholder(resId);
        noCacheOptions.placeholder(resId);
    }
    public static void setupErrorId(@DrawableRes int resId){
        options.error(resId);
        noCacheOptions.error(resId);
    }

    public static final RequestOptions options = new RequestOptions()
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .centerCrop()
            .priority(Priority.HIGH);


    public static final RequestOptions noCacheOptions = new RequestOptions()
            .skipMemoryCache(true)
            .diskCacheStrategy(DiskCacheStrategy.NONE)
            .centerCrop()
            .priority(Priority.HIGH);

    /**
     * 加载图片
     *
     * @param mContext
     * @param url
     * @param imageView
     */
    public static void loadImage(Context mContext, String url, ImageView imageView) {
        if (imageView == null) {
            throw new IllegalArgumentException("argument error");
        }
        GlideApp.with(mContext).load(url).apply(options).into(imageView);
    }

    /**
     * 加载Uri图片
     *
     * @param mContext
     * @param uri
     * @param imageView
     */
    public static void loadUriImage(Context mContext, Uri uri, ImageView imageView) {
        if (imageView == null) {
            throw new IllegalArgumentException("argument error");
        }
        GlideApp.with(mContext).load(uri).apply(options).into(imageView);
    }

}
