package com.example.sotpnmain.activities;

import com.example.sotpnmain.utils.BalanceManager;
import com.example.sotpnmain.models.transaction;
import com.example.sotpnmain.utils.CryptoUtils;
import com.example.sotpnmain.bluetooth.AcceptThread;
import com.example.sotpnmain.bluetooth.BluetoothServices;
import com.example.sotpnmain.utils.TransactionManager;
import com.example.sotpnmain.utils.PinManager;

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
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.sotpnmain.R;

import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    BluetoothServices bluetoothService;
    TextView deviceIdText, balanceText;
    Button sendBtn, receiveBtn, historyBtn;

    BluetoothAdapter bluetoothAdapter;

    private BroadcastReceiver balanceReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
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
        Button addMoneyBtn = findViewById(R.id.addMoneyBtn);

        addMoneyBtn.setOnClickListener(v ->
                startActivity(new Intent(this, AddMoneyActivity.class))
        );

        bluetoothService = new BluetoothServices();
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Bluetooth not supported ❌", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            startActivity(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE));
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(balanceReceiver,
                    new IntentFilter("BALANCE_UPDATED"),
                    RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(balanceReceiver, new IntentFilter("BALANCE_UPDATED"));
        }

        // SET PIN FIRST TIME
        if (!PinManager.isPinSet(this)) {
            EditText pinInput = new EditText(this);
            pinInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER |
                    android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);

            new android.app.AlertDialog.Builder(this)
                    .setTitle("Set Transaction PIN")
                    .setView(pinInput)
                    .setCancelable(false)
                    .setPositiveButton("Set", (d, w) -> {
                        String pin = pinInput.getText().toString();
                        if (pin.length() >= 4) {
                            PinManager.setPin(this, pin);
                            Toast.makeText(this, "PIN Set ✅", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "PIN must be 4 digits", Toast.LENGTH_SHORT).show();
                            recreate();
                        }
                    })
                    .show();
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
                startActivity(new Intent(this, HistoryActivity.class))
        );
    }

    private void updateBalanceUI() {
        int balance = BalanceManager.getBalance(this);
        balanceText.setText("Balance: ₹" + balance);
    }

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

            // PIN UI (4 box)
            View view = getLayoutInflater().inflate(R.layout.dialog_pin, null);

            EditText p1 = view.findViewById(R.id.pin1);
            EditText p2 = view.findViewById(R.id.pin2);
            EditText p3 = view.findViewById(R.id.pin3);
            EditText p4 = view.findViewById(R.id.pin4);

            p1.addTextChangedListener(new SimpleTextWatcher(() -> p2.requestFocus()));
            p2.addTextChangedListener(new SimpleTextWatcher(() -> p3.requestFocus()));
            p3.addTextChangedListener(new SimpleTextWatcher(() -> p4.requestFocus()));

            new android.app.AlertDialog.Builder(this)
                    .setTitle("Enter PIN")
                    .setView(view)
                    .setCancelable(false)
                    .setPositiveButton("Verify", (dialog, which) -> {

                        String pin = p1.getText().toString() +
                                p2.getText().toString() +
                                p3.getText().toString() +
                                p4.getText().toString();

                        if (pin.length() != 4) {
                            Toast.makeText(this, "Enter 4 digit PIN", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (!PinManager.verifyPin(this, pin)) {
                            Toast.makeText(this, "Wrong PIN ❌", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        proceedTransaction(device, input);

                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }
    }

    private void proceedTransaction(BluetoothDevice device, String input) {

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

                transaction tx = new transaction(senderId, receiverId, amount, deviceModel, "DEBIT");

                String dataToSign = tx.senderId + tx.receiverId + tx.amount + tx.timestamp;
                tx.signature = CryptoUtils.generateSignature(dataToSign);

                String json = tx.toJSON().toString();

                bluetoothService.connect(device);

                while (!bluetoothService.isConnected()) {
                    Thread.sleep(100);
                }

                bluetoothService.sendData(json);

                int newBalance = currentBalance - amount;
                BalanceManager.updateBalance(this, newBalance);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Transaction Sent ✅", Toast.LENGTH_SHORT).show();
                    updateBalanceUI();
                    try {
                        JSONObject txObj = tx.toJSON();
                        txObj.put("type", "DEBIT");

                        TransactionManager.addTransaction(getApplicationContext(), txObj);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Send Failed ❌", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}

// helper class
class SimpleTextWatcher implements android.text.TextWatcher {

    Runnable onText;

    SimpleTextWatcher(Runnable r) {
        onText = r;
    }

    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

    public void onTextChanged(CharSequence s, int start, int before, int count) {
        if (s.length() == 1) onText.run();
    }

    public void afterTextChanged(android.text.Editable s) {}
}