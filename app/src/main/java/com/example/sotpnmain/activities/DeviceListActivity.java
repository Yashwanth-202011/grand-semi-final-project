package com.example.sotpnmain.activities;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Set;

public class DeviceListActivity extends AppCompatActivity {

    BluetoothAdapter adapter;
    ArrayList<BluetoothDevice> deviceList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ListView listView = new ListView(this);
        setContentView(listView);

        adapter = BluetoothAdapter.getDefaultAdapter();

        Set<BluetoothDevice> pairedDevices = adapter.getBondedDevices();

        ArrayList<String> names = new ArrayList<>();

        for (BluetoothDevice device : pairedDevices) {
            deviceList.add(device);
            names.add(device.getName() + "\n" + device.getAddress());
        }

        ArrayAdapter<String> adapterUI = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                names
        );

        listView.setAdapter(adapterUI);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            BluetoothDevice selectedDevice = deviceList.get(position);

            Intent intent = new Intent();
            intent.putExtra("device", selectedDevice);
            setResult(RESULT_OK, intent);
            finish();
        });
    }
}