package com.example.sotpnmain.bluetooth;

import android.content.Context;
import com.example.sotpnmain.utils.BalanceManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.util.Log;

import com.example.sotpnmain.utils.CryptoUtils;
import com.example.sotpnmain.utils.TransactionManager;

import org.json.JSONObject;

import java.io.InputStream;
import java.util.UUID;

public class AcceptThread extends Thread {

    private final BluetoothServerSocket serverSocket;

    private static final UUID UUID_SOTPN =
            UUID.fromString("12345678-1234-1234-1234-123456789abc");

    private Context context;
    private boolean running = true;

    public AcceptThread(BluetoothAdapter adapter, Context context) throws Exception {
        this.context = context;
        serverSocket = adapter.listenUsingRfcommWithServiceRecord("SOTPN", UUID_SOTPN);
    }

    public void run() {
        while (running) {
            BluetoothSocket socket = null;
            InputStream is = null;

            try {
                socket = serverSocket.accept(); // wait for connection

                is = socket.getInputStream();
                byte[] buffer = new byte[2048];
                int bytes = is.read(buffer);

                if (bytes == -1) continue;

                String message = new String(buffer, 0, bytes);
                Log.d("SOTPN", "Received: " + message);

                JSONObject obj = new JSONObject(message);

                String sender = obj.getString("senderId");
                String receiver = obj.getString("receiverId");
                int amount = obj.getInt("amount");
                long timestamp = obj.getLong("timestamp");
                String signature = obj.getString("signature");

                String data = sender + receiver + amount + timestamp;
                String expectedSignature = CryptoUtils.generateSignature(data);

                if (signature.equals(expectedSignature)) {

                    int currentBalance = BalanceManager.getBalance(context);
                    Log.d("BALANCE_DEBUG", "Receiver Before: " + currentBalance);

                    int newBalance = currentBalance + amount;
                    BalanceManager.updateBalance(context, newBalance);

                    Intent intent = new Intent("BALANCE_UPDATED");
                    context.sendBroadcast(intent);

                    Log.d("BALANCE_DEBUG", "Receiver After: " + newBalance);
                    Log.d("SOTPN", "Transaction Verified ✅");
                    JSONObject txObj = new JSONObject();
                    txObj.put("senderId", sender);
                    txObj.put("receiverId", receiver);
                    txObj.put("amount", amount);
                    txObj.put("timestamp", timestamp);
                    txObj.put("type", "CREDIT");

                    TransactionManager.addTransaction(context, txObj);

                    new android.os.Handler(context.getMainLooper()).post(() -> {
                        android.widget.Toast.makeText(
                                context,
                                "Received ₹" + amount + " ✅",
                                android.widget.Toast.LENGTH_LONG
                        ).show();
                    });

                } else {
                    Log.d("SOTPN", "Invalid Transaction ❌");
                }

            } catch (SecurityException se) {
                Log.e("SOTPN", "Permission missing!", se);

            } catch (Exception e) {
                Log.e("SOTPN", "Error in AcceptThread", e);

            } finally {
                try {
                    if (is != null) is.close();
                    if (socket != null) socket.close();
                } catch (Exception e) {
                    Log.e("SOTPN", "Close error", e);
                }
            }
        }
    }

    public void cancel() {
        running = false;
        try {
            serverSocket.close();
        } catch (Exception e) {
            Log.e("SOTPN", "Server close error", e);
        }
    }
}