# 🔐 OTPVault: The Next-Gen OTP Engine

[![Java Version](https://img.shields.io/badge/Java-21-orange.svg?style=for-the-badge&logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.2-spring.svg?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![Redis](https://img.shields.io/badge/Redis-7.0-red.svg?style=for-the-badge&logo=redis)](https://redis.io/)
[![Build Status](https://img.shields.io/badge/Build-Passing-brightgreen.svg?style=for-the-badge)](#build--install-instructions)

Welcome to **OTPVault**, a production-ready, highly modularized Java Spring Boot 3 engine built for generating, storing, verifying, and throttling One-Time Passwords (OTPs). By utilizing **Redis** as its primary in-memory store, it delivers low-latency verification, rate-limiting protections, and automatic session cleanup out of the box.

This repository focuses on **Module 1 (Domain Common Utilities)** and **Module 2 (Redis Repository Integration Layer)**.

---

## 🛠️ System Architecture

OTPVault is split into modular layers to isolate domain logic from infrastructure details.

```mermaid
graph TD
    subgraph infrastructure [Infrastructure & Data Layer]
        otp-repository["🗄️ otp-repository (Module 2)"]
    end
    subgraph domain [Core Logic & Domain Layer]
        otp-common["⚙️ otp-common (Module 1)"]
    end
    
    otp-repository --> |Depends on| otp-common
    style otp-repository fill:#ffccd5,stroke:#ff4d6d,stroke-width:2px;
    style otp-common fill:#e2e2ff,stroke:#5c5cff,stroke-width:2px;
```

*   **`otp-common` (Module 1)**: The core domain foundation. Contains custom exceptions for user state verification (spam detection, lockout, validation) and the cryptographically secure random OTP generator.
*   **`otp-repository` (Module 2)**: The database integration wrapper. Leverages Spring Data Redis (`StringRedisTemplate`) to manage volatile memory keys, handle TTL policies, and perform atomic operations.

---

## ⚡ Redis Key & TTL Schema

OTPVault uses dynamic, time-sensitive key mapping to handle security states. No database persistence is needed; everything is powered by Redis' native TTL:

| Key Template | Redis Data Type | TTL (Time-To-Live) | Security Function |
| :--- | :--- | :--- | :--- |
| `otp:{email}` | `String` | **300 seconds** (5 mins) | Active OTP code (e.g. `"408192"`) |
| `attempts:{email}` | `String` (Atomic Counter) | **300 seconds** (5 mins) | Tracks failed entries. Blocks verification after **3 failures** to prevent brute-forcing. |
| `cooldown:{email}` | `String` | **60 seconds** (1 min) | Lockout flag to prevent spamming requests. |

---

## 📦 Modules Directory Breakdown

### 🧬 Module 1: `otp-common`
Provides standalone utilities and domain errors:
*   [OtpGenerator.java](otp-common/src/main/java/com/example/otp/common/util/OtpGenerator.java): Generates secure 6-digit numeric codes using `java.security.SecureRandom`.
*   `exception/`:
    *   `OtpException`: Root domain exception.
    *   `OtpSpamException` ⚠️: Triggered when user attempts to request an OTP before the 60s cooldown expires.
    *   `OtpExpiredException` ⏳: Triggered if the code was entered after 5 minutes (TTL deleted).
    *   `OtpBlockedException` 🚫: Triggered if the user fails verification 3 times consecutively.
    *   `OtpInvalidException` ❌: Triggered on incorrect code entry.

### 🗃️ Module 2: `otp-repository`
Deals with infrastructure configs and database operations:
*   [RedisConfig.java](otp-repository/src/main/java/com/example/otp/repository/config/RedisConfig.java): Sets up key serializers and connection factories for `StringRedisTemplate`.
*   [OtpRepository.java](otp-repository/src/main/java/com/example/otp/repository/repository/OtpRepository.java): Manages atomic Redis operations.

---

## 🚀 Build & Install Instructions

The project includes a **Maven Wrapper (`mvnw`)**, meaning you don't even need Maven installed locally to run it.

### Prerequisites
*   Java JDK 21+
*   A running Redis server (local or Dockerized)

### Steps to Compile
1.  Clone this repository:
    ```bash
    git clone https://github.com/muskanuppal08/OTPVault.git
    cd OTPVault
    ```
2.  Compile and install modules locally using the wrapper:
    ```bash
    ./mvnw clean install -DskipTests
    ```
    *This command compiles both `otp-common` and `otp-repository`, packages their code, and registers them locally for dependency resolution.*

---

## 🔮 Future Scope & Enhancements

We plan to expand OTPVault to support the following advanced capabilities:

> [!TIP]
> **Multi-Channel Delivery**
> Integrate Twilio (SMS), SendGrid (Email), or AWS SNS to dispatch the generated codes directly to user devices.

> [!IMPORTANT]
> **Cryptographic Hashing**
> Hash the OTPs using SHA-256 before saving them in Redis to prevent inspection by unauthorized database administrators.

> [!CAUTION]
> **Dynamic Exponential Backoffs**
> Replace the flat 3-attempt block with progressive lockouts (e.g., 15 mins block on 3rd fail, 2 hours on 6th, 24 hours on 9th) to stop advanced automated brute-force scripts.
