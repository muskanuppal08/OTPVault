# 🔐 OTPVault: The Next-Gen OTP Engine

[![Java Version](https://img.shields.io/badge/Java-21-orange.svg?style=for-the-badge&logo=openjdk)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.2-spring.svg?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![Redis](https://img.shields.io/badge/Redis-7.0-red.svg?style=for-the-badge&logo=redis)](https://redis.io/)
[![Build Status](https://img.shields.io/badge/Build-Passing-brightgreen.svg?style=for-the-badge)](#build--install-instructions)

Welcome to **OTPVault**, a production-ready, highly modularized Java Spring Boot 3 engine built for generating, storing, verifying, and throttling One-Time Passwords (OTPs). By utilizing **Redis** as its primary in-memory store, it delivers low-latency verification, rate-limiting protections, and automatic session cleanup out of the box.

---

## 🛠️ System Architecture

OTPVault is split into modular layers to isolate domain logic, database operations, business policies, and web layers.

```mermaid
graph TD
    subgraph web [Web & Controller Layer]
        otp-api["🌐 otp-api (Module 4)"]
    end
    subgraph business [Service Policy Layer]
        otp-service["⚙️ otp-service (Module 3)"]
    end
    subgraph infrastructure [Infrastructure & Data Layer]
        otp-repository["🗄️ otp-repository (Module 2)"]
    end
    subgraph domain [Core Logic Layer]
        otp-common["🧬 otp-common (Module 1)"]
    end

    otp-api --> otp-service
    otp-service --> otp-repository
    otp-repository --> otp-common
    otp-api --> otp-common

    style otp-api fill:#e0f7fa,stroke:#00acc1,stroke-width:2px;
    style otp-service fill:#fff3e0,stroke:#fb8c00,stroke-width:2px;
    style otp-repository fill:#ffccd5,stroke:#ff4d6d,stroke-width:2px;
    style otp-common fill:#e2e2ff,stroke:#5c5cff,stroke-width:2px;
```

*   **`otp-common` (Module 1)**: Domain helpers, base and specialized validation exceptions, and the secure random OTP generator.
*   **`otp-repository` (Module 2)**: Establishes Redis configurations and directly operates key actions using `StringRedisTemplate`.
*   **`otp-service` (Module 3)**: Orchestrates business rules, failed verification blocks, and spam prevention.
*   **`otp-api` (Module 4)**: Exposes endpoints, coordinates DTO validations, intercepts core exceptions globally, and launches the Spring Boot application runner.

---

## ⚡ Redis Key & TTL Schema

OTPVault uses dynamic, time-sensitive key mapping to handle security states. No database persistence is needed; everything is powered by Redis' native TTL:

| Key Template | Redis Data Type | TTL (Time-To-Live) | Security Function |
| :--- | :--- | :--- | :--- |
| `otp:{email}` | `String` | **300 seconds** (5 mins) | Active OTP code (e.g. `"408192"`) |
| `attempts:{email}` | `String` (Atomic Counter) | **300 seconds** (5 mins) | Tracks failed entries. Blocks verification after **3 failures** to prevent brute-forcing. |
| `cooldown:{email}` | `String` | **60 seconds** (1 min) | Lockout flag to prevent spamming requests. |

---

## 🌐 API Specifications & Swagger UI

Once the application is running, you can open and test all the endpoints via a built-in Postman-style UI at:
👉 **[http://localhost:8085/swagger-ui.html](http://localhost:8085/swagger-ui.html)**

### 1. Send OTP
*   **Endpoint**: `POST /api/otp/send`
*   **Payload**:
    ```json
    { "email": "test@example.com" }
    ```
*   **Response (200 OK)**:
    ```json
    {
      "timestamp": "2026-07-29T10:00:00.000",
      "status": 200,
      "message": "OTP sent successfully",
      "data": {
        "otp": "418302",
        "notice": "In production, this OTP is sent to your email."
      }
    }
    ```

### 2. Verify OTP
*   **Endpoint**: `POST /api/otp/verify`
*   **Payload**:
    ```json
    { "email": "test@example.com", "otp": "418302" }
    ```
*   **Response (200 OK)**: Successful verification deletes the keys immediately.

### 3. Resend OTP
*   **Endpoint**: `POST /api/otp/resend`
*   **Payload**:
    ```json
    { "email": "test@example.com" }
    ```
*   **Response (200 OK)**: Overwrites the old OTP and resets TTL parameters.

---

## 🚀 Build & Run Instructions

### Run via Docker (Recommended & Easiest)
Ensure **Docker Desktop** is open, and run:
```bash
docker compose up --build
```
*This command compiles the project inside Docker, spins up Redis, and hosts the API on port `8085`.*

### Run Local Development
1.  Ensure local Redis is running on port `6379`.
2.  Build and install the modules:
    ```bash
    ./mvnw clean install
    ```
3.  Start the Spring Boot application:
    ```bash
    ./mvnw -pl otp-api spring-boot:run
    ```

---

## 🔮 Future Scope & Enhancements

> [!TIP]
> **Multi-Channel Delivery**
> Integrate Twilio (SMS), SendGrid (Email), or AWS SNS to dispatch the generated codes directly to user devices.

> [!IMPORTANT]
> **Cryptographic Hashing**
> Hash the OTPs using SHA-256 before saving them in Redis to prevent inspection by unauthorized database administrators.

> [!CAUTION]
> **Dynamic Exponential Lockouts**
> Replace the flat 3-attempt block with progressive lockouts (e.g., 15 mins block on 3rd fail, 2 hours on 6th, 24 hours on 9th) to stop advanced automated brute-force scripts.
