package com.project.lib.util;

import android.annotation.SuppressLint;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@SuppressLint("SimpleDateFormat")
public class DateUtil {
    public static final SimpleDateFormat FORMAT_DATE = new SimpleDateFormat("dd-MM-yyyy");
    public static final SimpleDateFormat FORMAT_SERVER_DATE = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");

    public static String format(DateFormat format, long time) {
        try {
            return format.format(new Date(time));
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }

    }

    public static String format(DateFormat format, Object time) {
        try {
            return format.format(time);
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }

    }

    public static Date parse(DateFormat format, String date) {
        try {
            return format.parse(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
    }
}
