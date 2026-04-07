package com.example.sotpnmain.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PinManager {

    private static final String PREF = "PIN_PREF";
    private static final String KEY = "pin";

    public static void setPin(Context context, String pin) {
        SharedPreferences prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY, pin).apply();
    }

    public static String getPin(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        return prefs.getString(KEY, null);
    }

    public static boolean verifyPin(Context context, String inputPin) {
        String saved = getPin(context);
        return saved != null && saved.equals(inputPin);
    }

    public static boolean isPinSet(Context context) {
        return getPin(context) != null;
    }
}