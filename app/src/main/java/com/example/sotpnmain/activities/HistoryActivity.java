package com.example.sotpnmain.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sotpnmain.utils.TransactionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ListView listView = new ListView(this);
        setContentView(listView);

        ArrayList<String> list = new ArrayList<>();

        try {
            JSONArray array = TransactionManager.getTransactions(this);

            for (int i = array.length() - 1; i >= 0; i--) {
                JSONObject obj = array.getJSONObject(i);

                String type = obj.getString("type");
                int amount = obj.getInt("amount");

                list.add(type + " ₹" + amount);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        listView.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                list
        ));
    }
}