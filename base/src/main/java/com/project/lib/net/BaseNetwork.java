package com.project.lib.net;

import com.project.lib.base.BaseApplication;

import java.io.File;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

import okhttp3.Cache;
import okhttp3.OkHttpClient;
import retrofit2.Converter;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;

public abstract class BaseNetwork {

    /**
     * 多域名
     */
    private static final HashMap<String, Retrofit> retrofitHashMap = new HashMap<>();
    private final String mBaseUrl;
    private OkHttpClient okHttpClient;

    public BaseNetwork(String mBaseUrl) {
        this.mBaseUrl = mBaseUrl;
    }

    public Retrofit getRetrofit(Class<?> api) {
        if (retrofitHashMap.containsKey(api.getName())) {
            return retrofitHashMap.get(api.getName());
        }
        if (okHttpClient == null) {
            okHttpClient = BaseApplication.instance.getOkHttpClient();
        }
        Retrofit.Builder builder = new Retrofit.Builder();
        builder.baseUrl(mBaseUrl).client(okHttpClient);
        for (Converter.Factory factory : convertFactories()) {
            builder.addConverterFactory(factory);
        }
        builder.addCallAdapterFactory(RxJava3CallAdapterFactory.create());
        Retrofit retrofit = builder.build();
        retrofitHashMap.put(api.getName(), retrofit);
        return retrofit;
    }

//    /**
//     * 根据网络状况获取缓存的策略
//     */
//    public static String getCacheControl(boolean isNetworkAvailable) {
//        return isNetworkAvailable ? CACHE_CONTROL_AGE : CACHE_CONTROL_CACHE;
//    }

    public static OkHttpClient.Builder  getDefaultOkHttpBuilder() {
        Cache cache = new Cache(new File(BaseApplication.instance.getCacheDir(), "HttpCache"), 1024 * 1024 * 100);
        return new OkHttpClient.Builder().cache(cache)
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS);
    }

    public String getBaseUrl() {
        return mBaseUrl;
    }

    protected Converter.Factory[] convertFactories() {
        return new Converter.Factory[]{};
    }
}
