package com.example.sotpnmain.activities;

import com.example.sotpnmain.utils.BalanceManager;
import com.example.sotpnmain.models.transaction;
import com.example.sotpnmain.utils.CryptoUtils;
import com.example.sotpnmain.bluetooth.AcceptThread;
import com.example.sotpnmain.bluetooth.BluetoothServices;

import android.bluetooth.BluetoothDevice;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.content.Context;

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

    // 🔥 Broadcast Receiver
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

        // ✅ Bluetooth support check
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth not supported ❌", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // ✅ Enable Bluetooth if OFF
        if (!bluetoothAdapter.isEnabled()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivity(enableBtIntent);
        }

        requestPermissions();

        String deviceId = Settings.Secure.getString(
                getContentResolver(),
                Settings.Secure.ANDROID_ID
        );
        deviceIdText.setText("Device ID: " + deviceId);

        updateBalanceUI();

        BalanceManager.setBalanceListener(newBalance ->
                runOnUiThread(() ->
                        balanceText.setText("Balance: ₹" + newBalance))
        );

        balanceText.setText("Balance: ₹" + BalanceManager.getBalance(this));

        // ✅ Safe receiver registration
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(balanceReceiver,
                    new IntentFilter("BALANCE_UPDATED"),
                    RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(balanceReceiver,
                    new IntentFilter("BALANCE_UPDATED"));
        }

        sendBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, DeviceListActivity.class);
            startActivityForResult(intent, 1);
        });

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

        historyBtn.setOnClickListener(v ->
                Toast.makeText(this, "History clicked", Toast.LENGTH_SHORT).show());
    }

    private void updateBalanceUI() {
        int balance = BalanceManager.getBalance(this);
        balanceText.setText("Balance: ₹" + balance);
    }

    // ✅ FULL FIXED permissions
    private void requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_ADVERTISE
            }, 1);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION
            }, 1);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        try {
            unregisterReceiver(balanceReceiver);
        } catch (Exception ignored) {}

        // ✅ Stop Bluetooth service safely
        if (bluetoothService != null) {
            bluetoothService.stop();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == RESULT_OK) {

            BluetoothDevice device = data.getParcelableExtra("device");
            if (device == null) return;

            // ✅ Prevent NULL crash
            EditText amountInput = findViewById(R.id.amountInput);
            if (amountInput == null) {
                Toast.makeText(this, "Amount input not found ❌", Toast.LENGTH_SHORT).show();
                return;
            }

            String input = amountInput.getText().toString();

            if (input.isEmpty() || !input.matches("\\d+")) {
                Toast.makeText(this, "Enter valid amount", Toast.LENGTH_SHORT).show();
                return;
            }

            int amount = Integer.parseInt(input);
            int currentBalance = BalanceManager.getBalance(this);

            if (currentBalance < amount) {
                Toast.makeText(this, "Insufficient Balance ❌", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                try {
                    String senderId = Settings.Secure.getString(
                            getContentResolver(),
                            Settings.Secure.ANDROID_ID
                    );

                    String receiverId = device.getAddress();
                    String deviceModel = android.os.Build.MODEL;

                    transaction tx = new transaction(senderId, receiverId, amount, deviceModel);

                    String dataToSign = tx.senderId + tx.receiverId + tx.amount + tx.timestamp;
                    tx.signature = CryptoUtils.generateSignature(dataToSign);

                    String json = tx.toJSON().toString();

                    bluetoothService.connect(device);

                    // ✅ SAFE WAIT (instead of fixed sleep)
                    while (!bluetoothService.isConnected()) {
                        Thread.sleep(100);
                    }

                    bluetoothService.sendData(json);

                    int newBalance = currentBalance - amount;
                    BalanceManager.updateBalance(this, newBalance);

                    runOnUiThread(() -> {
                        Toast.makeText(this, "Transaction Sent ✅", Toast.LENGTH_SHORT).show();
                        updateBalanceUI();
                    });

                } catch (Exception e) {
                    Log.e("TX_ERROR", e.toString());
                    e.printStackTrace();

                    runOnUiThread(() ->
                            Toast.makeText(this, "Send Failed ❌", Toast.LENGTH_SHORT).show());
                }
            }).start();
        }
    }
}