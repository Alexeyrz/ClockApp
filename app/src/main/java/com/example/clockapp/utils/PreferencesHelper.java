package com.example.clockapp.utils;

import android.content.Context;
import androidx.preference.PreferenceManager;

public class PreferencesHelper {

    public static String getClockStyle(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getString("clock_style", "digital");
    }

    public static String getCityName(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getString("city_name", "Moscow");
    }

    public static int getClockSize(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getInt("clock_size", 64);
    }

    public static int getDateSize(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getInt("date_size", 24);
    }

    public static int getBrightnessLevel(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getInt("brightness_level", 100);
    }

    public static boolean isAutoBrightness(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean("auto_brightness", true);
    }

    public static String getAppTheme(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getString("app_theme", "auto");
    }

    public static String getNightStart(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getString("night_start", "20:00");
    }

    public static String getNightEnd(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getString("night_end", "07:00");
    }

    public static String getClockFont(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getString("clock_font", "monospace");
    }

    public static boolean showBattery(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean("show_battery", true);
    }

    public static boolean lockOrientation(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean("lock_orientation", false);
    }

    public static boolean isChargingKeepsScreenOn(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean("keep_screen_on_charging", true);
    }
}