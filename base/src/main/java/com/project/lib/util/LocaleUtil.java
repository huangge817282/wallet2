package com.project.lib.util;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;
import android.text.TextUtils;
import android.util.DisplayMetrics;

import com.blankj.utilcode.util.ObjectUtils;
import com.project.lib.base.BaseApplication;
import com.project.lib.helper.CacheHelper;

import java.util.Locale;

/**
 * Created by z on 2018/4/9.
 */

public class LocaleUtil {
    /**
     * 中文
     */
    public static final Locale LOCALE_SIMPLIFIED_CHINESE = Locale.SIMPLIFIED_CHINESE;
    /**
     * 英文
     */
    public static final Locale LOCALE_ENGLISH = Locale.ENGLISH;
    /**
     * 香港繁体
     */
    public static final Locale LOCALE_TRADITIONAL_CHINESE = Locale.TRADITIONAL_CHINESE;
    /**
     * 韩文
     */
    public static final Locale LOCALE_KOREA = Locale.KOREA;


    public static final Locale LOCALE_MALAYSIA = new Locale("ms", "MY");


    public static final Locale LOCAL_ARAB = new Locale("ar");

    /**
     * 印地语
     */
    public static final Locale LOCAL_HI_INDIAN = new Locale("hi", "IN");
    // 墨西哥语（西班牙）
    public static final Locale LOCALE_ES_SPANISH   = new Locale("es", "MX");
    public static final Locale LOCALE_TL_TAGALOG   = new Locale("tl", "PH");


    /**
     * 更新Locale
     *
     * @param pContext       Context
     * @param pNewUserLocale New User Locale
     */
    public static Context updateLocale(Context pContext, Locale pNewUserLocale) {
//        saveUserLocale(pNewUserLocale);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return wrapContext(pContext, pNewUserLocale);
        } else {
            applyLang(pContext, pNewUserLocale);
            return pContext;
        }
    }

    public static void applyLang(Context context, Locale locale) {
        Configuration configuration = context.getResources().getConfiguration();
        configuration.setLocale(locale);
        context.getResources().updateConfiguration(configuration, context.getResources().getDisplayMetrics());
    }

    @TargetApi(Build.VERSION_CODES.N)
    public static Context wrapContext(Context context, Locale locale) {
        Resources resources = context.getApplicationContext().getResources();
        Configuration configuration = resources.getConfiguration();
        configuration.setLocale(locale);
        LocaleList localeList = new LocaleList(locale);
        LocaleList.setDefault(localeList);
        configuration.setLocales(localeList);
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        return context.createConfigurationContext(configuration);
    }

    /**
     * 判断需不需要更新
     *
     * @param pContext       Context
     * @param pNewUserLocale New User Locale
     * @return true / false
     */
    public static boolean needUpdateLocale(Context pContext, Locale pNewUserLocale) {
        return pNewUserLocale != null && !getCurrentLocale(pContext).equals(pNewUserLocale);
    }

    /**
     * 获取当前的Locale
     *
     * @param pContext Context
     * @return Locale
     */
    public static Locale getCurrentLocale(Context pContext) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N ?
                pContext.getResources().getConfiguration().getLocales().get(0) :
                pContext.getResources().getConfiguration().locale;
    }

    /**
     * 保存用户设置的Locale
     *
     * @param locale Locale
     */
    public static void saveUserLocale(Locale locale) {
        if (locale.equals(LOCALE_SIMPLIFIED_CHINESE)) {
            CacheHelper.setPlatformLanguage("cn");
        } else if (locale.equals(LOCALE_TRADITIONAL_CHINESE)) {
            CacheHelper.setPlatformLanguage("hk");
        } else if (locale.equals(LOCALE_ENGLISH)) {
            CacheHelper.setPlatformLanguage("en");
        } else if (locale.equals(LOCALE_KOREA)) {
            CacheHelper.setPlatformLanguage("ko");
        } else if (locale.equals(LOCALE_MALAYSIA)) {
            CacheHelper.setPlatformLanguage("ms");
        } else if (locale.equals(LOCAL_ARAB)) {
            CacheHelper.setPlatformLanguage("ar");
        } else if (locale.equals(LOCAL_HI_INDIAN)
                || locale.equals(LOCALE_ES_SPANISH)
                || locale.equals(LOCALE_TL_TAGALOG) ) {
            CacheHelper.setPlatformLanguage(locale.getLanguage() + "_" + locale.getCountry());
        }

        Resources resources = BaseApplication.instance.getResources();
        Configuration config = resources.getConfiguration();
        DisplayMetrics dm = resources.getDisplayMetrics();
        config.setLocale(locale);//切换成中文繁体，其它语言以此类推，对于一些sdk中没有事先定义的语言常量，可以使用Locale的构造方法传入需要的语言字符
        resources.updateConfiguration(config, dm);
    }

    /**
     * 获取用户设置的Locale
     *
     * @return Locale
     */
    public static Locale getUserLocale() {
        String locale = CacheHelper.getPlatformLanguage();
        if (TextUtils.isEmpty(locale)) {
            return null;
        }
        switch (locale) {
            case "en":
                return LOCALE_ENGLISH;
            case "ko":
                return LOCALE_KOREA;
            case "hk":
                return LOCALE_TRADITIONAL_CHINESE;
            case "cn":
                return LOCALE_SIMPLIFIED_CHINESE;
            case "ms":
                return LOCALE_MALAYSIA;
            case "ar":
                return LOCAL_ARAB;
            case "hi_IN":
                return LOCAL_HI_INDIAN;
            case "es_MX":
                return LOCALE_ES_SPANISH;
            case "tl_PH":
                return LOCALE_TL_TAGALOG;
        }
        return null;
    }

    public static Locale getLocal(Context context) {
        Locale local = getCurrentLocale(context);
        String currentLanguage = local.getLanguage() + "_" + local.getCountry();
        if (currentLanguage.equalsIgnoreCase("zh_TW") || currentLanguage.equalsIgnoreCase("zh_HK")) {
            return LOCALE_TRADITIONAL_CHINESE;
        } else if (currentLanguage.equalsIgnoreCase("zh_CN")) {
            return LOCALE_SIMPLIFIED_CHINESE;
        } else if (currentLanguage.contains("ko")) {
            return LOCALE_KOREA;
        } else if (currentLanguage.contains("ms")) {
            return LOCALE_MALAYSIA;
        } else {
            return LOCALE_ENGLISH;
        }
    }

    public static Locale getAppLocal(Context context) {
        Locale userLocale = getUserLocale();
        return ObjectUtils.isNotEmpty(userLocale) ? userLocale : getLocal(context);//优先使用APP内置语言
    }

    public static String getLanguage(Context context) {
        return getLang(getAppLocal(context));
    }

    public static String getSysLanguage() {
        return getLang(Resources.getSystem().getConfiguration().locale);
    }

    /**
     * 23/10/25 不同系统获取到的Locale对象不一定是同一个，改为匹配字符串
     *
     * @param locale
     * @return
     */
    private static String getLang(Locale locale) {
        String defaultLang;
        String localeLanguage = locale.getLanguage().toLowerCase();
        switch (localeLanguage) {
            case "zh":
                switch (locale.getCountry().toUpperCase()) {
                    case "TW":
                    case "HK":
                        defaultLang = "hk";
                        break;
                    default:
                        defaultLang = locale.getScript().equalsIgnoreCase("Hant") ? "hk" : "cn";
                        break;
                }
                break;
            default:
                defaultLang = localeLanguage;
                break;
        }
        return defaultLang;
    }

    public static boolean isZh(Context context) {
        return getCurrentLocale(context).getLanguage().endsWith("zh");
    }

    /**
     * 根据接口返回的语言，来转换为标准格式语言
     * @param language
     * @return
     */
    public static Locale strLanguage2Locale(String language){
        if("Hindi".equalsIgnoreCase(language)){
            return new Locale("hi", "IN");
        } else if("English".equalsIgnoreCase(language)){
            return Locale.ENGLISH;
        } else if("Spanish".equalsIgnoreCase(language)){
            return new Locale("es", "MX");
        } else if("Filipino".equalsIgnoreCase(language)){
            return new Locale("tl", "PH");
        } else if("Chinese".equalsIgnoreCase(language)){
            return Locale.SIMPLIFIED_CHINESE;
        } else {
            return Locale.ENGLISH;
        }
    }

    /**
     * 根据接口返回的语言，转换成标准格式 values 对应的语言文件
     * @param locale
     * @return
     */
    public static String langMark(Locale locale) {
        LocaleUtil.saveUserLocale(locale);
        String language = locale.getLanguage();
        String country = locale.getCountry();
        return language + (country.isEmpty() ? "" : "_" + country);
    }

    public static String languageSwitch(String lang){
        if("en".equalsIgnoreCase(lang)){
            return "English";
        } else if("hi".equalsIgnoreCase(lang)){
            return "Hindi";
        } else if("es".equalsIgnoreCase(lang)){
            return "Spanish";
        } else if("tl".equalsIgnoreCase(lang)){
            return "Filipino";
        } else {
            return lang;
        }
    }

    /**
     * 货币 符号
     * @param name
     * @return
     */
    public static String currencySym(String name){
        return "$"; //""S/ ₦" ₹ $;
//        if("INR".equalsIgnoreCase(name)){
//            return "₹";
//        } else if("MXN".equalsIgnoreCase(name)){
//            return "$";
//        } else if("PHP".equalsIgnoreCase(name)){
//            return "₱";
//        } else if("CNY".equalsIgnoreCase(name)){
//            return "￥";
//        } else if("S/.".equalsIgnoreCase(name)){
//            return "￥";
//        } else {
//            return "$";
//        }
    }

}
