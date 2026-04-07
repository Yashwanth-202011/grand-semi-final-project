package com.example.sotpnmain.bluetooth;

import android.bluetooth.BluetoothAdapter;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;

import java.io.OutputStream;
import java.util.UUID;

public class BluetoothServices {

    private BluetoothAdapter adapter;
    private BluetoothSocket socket;

    private static final UUID UUID_SOTPN =
            UUID.fromString("12345678-1234-1234-1234-123456789abc");

    public BluetoothServices() {
        adapter = BluetoothAdapter.getDefaultAdapter();
    }

    public BluetoothAdapter getAdapter() {
        return adapter;
    }

    public void connect(BluetoothDevice device) throws Exception {
        socket = device.createRfcommSocketToServiceRecord(UUID_SOTPN);
        socket.connect();
    }

    public void sendData(String message) throws Exception {
        if (socket != null) {
            OutputStream os = socket.getOutputStream();
            os.write(message.getBytes());
        }
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected();
    }

    public void stop() {
        try {
            if (socket != null) {
                socket.close();
                socket = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}