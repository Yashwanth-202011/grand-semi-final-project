# SOTPN Main: Secure Offline Transaction System

A native Android application designed for secure, offline, peer-to-peer (P2P) monetary transactions using Bluetooth communication. This system allows users to transfer funds without the need for an active internet connection, ensuring financial accessibility in remote or disconnected environments.

## 🚀 Features

- **Offline P2P Transfers**: Send and receive money via Bluetooth.
- **Secure Authentication**: Transaction authorization via a 4-digit PIN.
- **Digital Signatures**: Cryptographic signing of transaction payloads to ensure integrity and non-repudiation.
- **Transaction History**: Local record of all credits and debits.
- **Balance Management**: Automated local balance tracking.
- **Device Identification**: Unique device IDs based on Android System IDs.

## 🏗 Architecture Diagram

The "simplest way" to understand how the app works:

```mermaid
graph TD
    subgraph UI_Layer ["Presentation Layer (Activities)"]
        MA[MainActivity]
        DL[DeviceListActivity]
        AM[AddMoneyActivity]
        HA[HistoryActivity]
    end

    subgraph Logic_Layer ["Business Logic"]
        TM[TransactionManager]
        BM[BalanceManager]
        PM[PinManager]
        CU[CryptoUtils]
    end

    subgraph Comm_Layer ["Communication (Bluetooth)"]
        BS[BluetoothServices]
        AT[AcceptThread - Receiver]
        CT[ConnectThread - Sender]
    end

    subgraph Storage ["Data Layer"]
        DB[(Local Storage / JSON)]
    end

    %% Flow
    MA -->|Initiates| DL
    DL -->|Selects Device| CT
    MA -->|Verifies PIN| PM
    MA -->|Signs Data| CU
    CT -->|Sends JSON| AT
    AT -->|Receives JSON| TM
    TM -->|Updates| BM
    TM -->|Logs| DB
    BM -->|Saves| DB
```

## 🛠 Tech Stack

- **Language**: Java
- **Platform**: Android (Native)
- **Protocol**: Bluetooth Classic (SPP)
- **Security**: Digital Signatures (SHA256/RSA or HMAC)
- **Build System**: Gradle (Kotlin DSL)

## 📦 Getting Started

### Prerequisites
- Android Studio Iguana or newer.
- Android device with Bluetooth support (Android 6.0+).

### Installation
1. Clone the repository.
2. Open the project in Android Studio.
3. Sync Gradle and build the project.
4. Deploy to two Android devices to test P2P transfers.

## 🔒 Security Model

1. **PIN Protection**: Every outgoing transaction requires a user-defined PIN.
2. **Device Binding**: Transactions are tied to the unique `ANDROID_ID` of the device.
3. **Payload Integrity**: Transaction data is hashed and signed before transmission to prevent tampering during the Bluetooth handshake.

---
*Developed for the Grand Semi-Final Project.*
