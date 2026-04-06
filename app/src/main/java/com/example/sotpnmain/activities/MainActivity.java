package com.example.sotpnmain.activities;

import com.example.sotpnmain.utils.BalanceManager;
import com.example.sotpnmain.models.transaction;
import com.example.sotpnmain.utils.CryptoUtils;
import com.example.sotpnmain.bluetooth.AcceptThread;

import android.bluetooth.BluetoothDevice;
import android.widget.Toast;
import android.content.Intent;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.content.Context;

import com.example.sotpnmain.bluetooth.BluetoothServices;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.sotpnmain.R;

public class MainActivity extends AppCompatActivity {

    BluetoothServices bluetoothService;

    TextView deviceIdText, balanceText;
    Button sendBtn, receiveBtn, historyBtn;

    BluetoothAdapter bluetoothAdapter;

    // 🔥 Broadcast Receiver for real-time balance update
    private BroadcastReceiver balanceReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            Log.d("BALANCE_DEBUG", "Broadcast received → Updating UI");
            updateBalanceUI();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        deviceIdText = findViewById(R.id.deviceIdText);
        balanceText = findViewById(R.id.balanceText);
        sendBtn = findViewById(R.id.sendBtn);
        receiveBtn = findViewById(R.id.receiveBtn);
        historyBtn = findViewById(R.id.historyBtn);

        bluetoothService = new BluetoothServices();
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        requestPermissions();

        // 🔹 Device ID
        String deviceId = Settings.Secure.getString(
                getContentResolver(),
                Settings.Secure.ANDROID_ID
        );
        deviceIdText.setText("Device ID: " + deviceId);

        // 🔹 Initial balance
        updateBalanceUI();

        // 🔥 Register BroadcastReceiver
        registerReceiver(balanceReceiver, new IntentFilter("BALANCE_UPDATED"));

        // 🔹 Send button
        sendBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, DeviceListActivity.class);
            startActivityForResult(intent, 1);
        });

        // 🔹 Receive button
        receiveBtn.setOnClickListener(v -> {
            new Thread(() -> {
                try {
                    AcceptThread acceptThread = new AcceptThread(bluetoothAdapter, this);
                    acceptThread.start();

                    runOnUiThread(() ->
                            Toast.makeText(this, "Waiting for connection...", Toast.LENGTH_SHORT).show());

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        });

        // 🔹 History button
        historyBtn.setOnClickListener(v ->
                Toast.makeText(this, "History clicked", Toast.LENGTH_SHORT).show());
    }

    // 🔹 Update UI balance
    private void updateBalanceUI() {
        int balance = BalanceManager.getBalance(this);
        balanceText.setText("Balance: ₹" + balance);
    }

    private void requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.ACCESS_FINE_LOCATION
            }, 1);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION
            }, 1);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 🔥 Prevent memory leak
        unregisterReceiver(balanceReceiver);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK) {
            BluetoothDevice device = data.getParcelableExtra("device");

            new Thread(() -> {
                try {
                    String senderId = "userA";
                    String receiverId = "userB";
                    int amount = 100;
                    String deviceModel = android.os.Build.MODEL;

                    transaction tx = new transaction(senderId, receiverId, amount, deviceModel);

                    String dataToSign = tx.senderId + tx.receiverId + tx.amount + tx.timestamp;
                    tx.signature = CryptoUtils.generateSignature(dataToSign);

                    String json = tx.toJSON().toString();

                    int currentBalance = BalanceManager.getBalance(this);

                    Log.d("BALANCE_DEBUG", "Before Send: " + currentBalance);

                    if (currentBalance < amount) {
                        runOnUiThread(() ->
                                Toast.makeText(this, "Insufficient Balance ❌", Toast.LENGTH_SHORT).show());
                        return;
                    }

                    // 🔥 Send first
                    bluetoothService.connect(device);
                    bluetoothService.sendData(json);

                    // 🔥 Deduct after send
                    int newBalance = currentBalance - amount;
                    BalanceManager.updateBalance(this, newBalance);

                    Log.d("BALANCE_DEBUG", "After Deduction: " + newBalance);

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Transaction Sent ✅", Toast.LENGTH_SHORT).show();
                        updateBalanceUI();
                    });

                } catch (Exception e) {
                    Log.e("TX_ERROR", e.toString());

                    runOnUiThread(() ->
                            Toast.makeText(this, "Send Failed ❌", Toast.LENGTH_SHORT).show());
                }
            }).start();
        }
    }
}