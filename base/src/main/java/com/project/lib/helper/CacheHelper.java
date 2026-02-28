package com.project.lib.helper;

import android.location.Location;

import com.project.lib.util.CacheUtil;

public class CacheHelper {
    public static String PLATFORM_LANGUAGE = "PLATFORM_LANGUAGE";
    public static String LOCATION = "location";

    public static void setPlatformLanguage(String lang) {
        CacheUtil.encode(PLATFORM_LANGUAGE, lang);
    }

    public static String getPlatformLanguage() {
        return CacheUtil.decodeString(PLATFORM_LANGUAGE);
    }

    public static void setLastKnownLocation(Location location) {
        CacheUtil.encode(LOCATION, location);
    }

    public static Location getLastKnownLocation() {
        return CacheUtil.decodeParcelable(LOCATION, Location.class);
    }

}
