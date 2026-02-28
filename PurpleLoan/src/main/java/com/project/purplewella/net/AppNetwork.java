package com.project.purplewella.net;


import com.project.lib.net.BaseNetwork;
import com.project.purplewella.BuildConfig;

import retrofit2.Converter;

public class AppNetwork extends BaseNetwork {

    private static volatile AppNetwork sInstance;

    public AppNetwork(String mBaseUrl) {
        super(mBaseUrl);
    }

    public static synchronized AppNetwork getInstance() {
        if (sInstance == null) {
            synchronized (AppNetwork.class) {
                if (sInstance == null) {
                    sInstance = new AppNetwork(BuildConfig.DOMAIN);
                }
            }
        }
        return sInstance;
    }

    public static <T> T getApi(Class<T> clazz) {
        return getInstance().getRetrofit(AppNetwork.class).create(clazz);
    }

    @Override
    protected Converter.Factory[] convertFactories() {
        return new Converter.Factory[]{AppGsonConvertFactory.create()};
    }

}
