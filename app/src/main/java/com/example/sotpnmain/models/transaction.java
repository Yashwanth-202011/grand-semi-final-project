package com.example.sotpnmain.models;

import org.json.JSONObject;
import java.util.UUID;

public class transaction {

    public String senderId;
    public String receiverId;
    public int amount;
    public long timestamp;
    public String transactionId;
    public String deviceId;
    public String signature;
    public String type; // CREDIT or DEBIT

    public transaction(String senderId, String receiverId, int amount, String deviceId, String type) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.amount = amount;
        this.timestamp = System.currentTimeMillis();
        this.transactionId = UUID.randomUUID().toString();
        this.deviceId = deviceId;
        this.type = type;
    }

    public JSONObject toJSON() throws Exception {
        JSONObject obj = new JSONObject();
        obj.put("senderId", senderId);
        obj.put("receiverId", receiverId);
        obj.put("amount", amount);
        obj.put("timestamp", timestamp);
        obj.put("transactionId", transactionId);
        obj.put("deviceId", deviceId);
        obj.put("signature", signature);
        return obj;
    }
}