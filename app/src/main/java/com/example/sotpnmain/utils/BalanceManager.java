package com.example.sotpnmain.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class BalanceManager {

    private static final String PREF_NAME = "SOTPN_PREF";
    private static final String KEY_BALANCE = "balance";

    public static int getBalance(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_BALANCE, 1000); // default = 1000
    }

    public static void updateBalance(Context context, int newBalance) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_BALANCE, newBalance).apply();
    }
}