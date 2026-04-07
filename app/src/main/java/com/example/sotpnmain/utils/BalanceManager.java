package com.example.sotpnmain.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class BalanceManager {

    private static final String PREF_NAME = "SOTPN_PREF";
    private static final String KEY_BALANCE = "balance";

    // 🔥 Observer interface for auto-refresh
    public interface BalanceListener {
        void onBalanceChanged(int newBalance);
    }

    private static BalanceListener listener;

    // Set listener (Activity will implement)
    public static void setBalanceListener(BalanceListener l) {
        listener = l;
    }

    // Get current balance
    public static int getBalance(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_BALANCE, 1000);
    }

    // Update balance and notify listener
    public static void updateBalance(Context context, int newBalance) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_BALANCE, newBalance).apply();

        if (listener != null) {
            listener.onBalanceChanged(newBalance);
        }
    }
}