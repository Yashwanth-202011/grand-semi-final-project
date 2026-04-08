# SOTPN Bluetooth API Protocol

This document describes the communication protocol used by the SOTPN (Secure Offline Transaction Peer-to-Peer Network) application for transferring funds via Bluetooth.

## 📡 Connection Details

- **Service Name**: `SOTPN`
- **Protocol**: RFCOMM (Radio Frequency Communication)
- **UUID**: `12345678-1234-1234-1234-123456789abc`
- **Port**: Dynamic (Service Discovery Protocol used)

## 📩 Message Format

All messages exchanged between devices are UTF-8 encoded **JSON** objects.

### 1. Transaction Payload

Sent from the **Sender** to the **Receiver** to initiate a transfer.

| Key | Type | Description |
| :--- | :--- | :--- |
| `senderId` | `string` | The unique Android ID of the sending device. |
| `receiverId` | `string` | The Bluetooth MAC address or unique ID of the receiving device. |
| `amount` | `integer` | The amount to be transferred in INR (₹). |
| `timestamp` | `long` | Epoch time in milliseconds when the transaction was created. |
| `transactionId` | `string` | A unique UUID generated for this specific transaction. |
| `deviceId` | `string` | The hardware model name (e.g., "Pixel 7"). |
| `signature` | `string` | A HMAC/RSA signature hash of the string: `senderId + receiverId + amount + timestamp`. |

#### Example Request:
```json
{
    "senderId": "8f9a2b3c4d5e6f7g",
    "receiverId": "00:11:22:33:44:55",
    "amount": 500,
    "timestamp": 1712589000000,
    "transactionId": "f47ac10b-58cc-4372-a567-0e02b2c3d479",
    "deviceId": "Pixel 7 Pro",
    "signature": "a1b2c3d4e5f6g7h8i9j0..."
}
```

## 🛡 Verification Process

1. **Wait for Connection**: The receiver runs an `AcceptThread` listening on the SOTPN UUID.
2. **Read Buffer**: The incoming byte stream is read into a 2048-byte buffer.
3. **Parse JSON**: The stream is converted to a JSON object.
4. **Resign Data**: The receiver recreates the signature payload using the received `senderId`, `receiverId`, `amount`, and `timestamp`.
5. **Compare Signatures**:
   - If `signature == expectedSignature`, the transaction is accepted.
   - The receiver's local balance is updated (`BalanceManager`).
   - A `CREDIT` transaction entry is logged (`TransactionManager`).
6. **Alert User**: A system toast is displayed to the receiver.

## ⚠️ Error Handling

- **SecurityException**: Thrown if Bluetooth permissions (SCAN/CONNECT/ADVERTISE) are missing.
- **Malformed JSON**: If the receiver cannot parse the incoming string, the connection is closed without updating balances.
- **Signature Mismatch**: If signatures do not match, the transaction is logged as invalid and rejected.
