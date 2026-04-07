package com.example.sotpnmain.utils;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

public class TransactionManager {

    private static final String PREF = "TX_PREF";
    private static final String KEY = "transactions";

    public static void addTransaction(Context context, JSONObject tx) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);

            String oldData = prefs.getString(KEY, null);

            JSONArray array;

            if (oldData == null || oldData.isEmpty()) {
                array = new JSONArray();
            } else {
                array = new JSONArray(oldData);
            }

            array.put(tx);

            prefs.edit().putString(KEY, array.toString()).apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static JSONArray getTransactions(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
            String data = prefs.getString(KEY, null);

            if (data == null || data.isEmpty()) {
                return new JSONArray();
            }

            return new JSONArray(data);

        } catch (Exception e) {
            return new JSONArray();
        }
    }
}