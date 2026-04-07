package com.example.sotpnmain.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.sotpnmain.R;
import com.example.sotpnmain.utils.BalanceManager;
import com.example.sotpnmain.utils.TransactionManager;

import org.json.JSONObject;

public class AddMoneyActivity extends AppCompatActivity {

    EditText amountInput;
    Button addBtn, btn100, btn500, btn1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_money);

        amountInput = findViewById(R.id.amountInput);
        addBtn = findViewById(R.id.addBtn);
        btn100 = findViewById(R.id.btn100);
        btn500 = findViewById(R.id.btn500);
        btn1000 = findViewById(R.id.btn1000);

        btn100.setOnClickListener(v -> amountInput.setText("100"));
        btn500.setOnClickListener(v -> amountInput.setText("500"));
        btn1000.setOnClickListener(v -> amountInput.setText("1000"));

        addBtn.setOnClickListener(v -> {
            String input = amountInput.getText().toString();

            if (input.isEmpty() || !input.matches("\\d+")) {
                Toast.makeText(this, "Enter valid amount", Toast.LENGTH_SHORT).show();
                return;
            }

            int amount = Integer.parseInt(input);
            int current = BalanceManager.getBalance(this);

            new android.app.AlertDialog.Builder(this)
                    .setTitle("Confirm")
                    .setMessage("Add ₹" + amount + " to wallet?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        int newBalance = current + amount;
                        BalanceManager.updateBalance(this, newBalance);

                        try {
                            JSONObject txObj = new JSONObject();
                            txObj.put("senderId", "SELF");
                            txObj.put("receiverId", "SELF");
                            txObj.put("amount", amount);
                            txObj.put("timestamp", System.currentTimeMillis());
                            txObj.put("type", "CREDIT");

                            TransactionManager.addTransaction(getApplicationContext(), txObj);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        Toast.makeText(this, "Added ₹" + amount + " ✅", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }
}