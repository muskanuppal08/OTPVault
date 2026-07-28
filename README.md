# OTP Common & Repository Modules (OTPVault Modules 1 & 2)

This repository contains the core utilities and data access layers for the **OTP Authentication Service**. It is structured as a multi-module Maven project containing:
1. `otp-common`: Domain logic and exceptions.
2. `otp-repository`: Redis client configurations and repository layers.

---

## Architecture Overview

```
                  ┌──────────────┐
                  │otp-repository│ (RedisConfig, Direct access keys)
                  └──────┬───────┘
                         │
                         ▼
                  ┌──────────────┐
                  │  otp-common  │ (Custom Exceptions, Generator Utilities)
                  └──────────────┘
```

---

## Redis Key Design (Module 2)

All state and policy flows are managed atomically within Redis using the following key schema:

| Key Template | Value Type | TTL | Purpose |
| :--- | :--- | :--- | :--- |
| `otp:{email}` | String | 300s (5 mins) | Active OTP code (e.g., `"149302"`) |
| `attempts:{email}` | String (Integer) | 300s (5 mins) | Counts failed tries. Maximum limit is 3 before verification is locked. |
| `cooldown:{email}` | String | 60s (1 min) | Flag preventing API spamming (only 1 OTP request allowed per 60s). |

---

## Contents & Core Files

### Module 1: `otp-common`
* **[OtpGenerator.java](otp-common/src/main/java/com/example/otp/common/util/OtpGenerator.java)**: Generates secure random 6-digit verification codes using `java.security.SecureRandom`.
* **Domain Exceptions**: Specialized validation exceptions located under `com.example.otp.common.exception` (`OtpSpamException`, `OtpExpiredException`, `OtpBlockedException`, `OtpInvalidException`).

### Module 2: `otp-repository`
* **[RedisConfig.java](otp-repository/src/main/java/com/example/otp/repository/config/RedisConfig.java)**: Registers configuration beans for `StringRedisTemplate` to communicate with Redis.
* **[OtpRepository.java](otp-repository/src/main/java/com/example/otp/repository/repository/OtpRepository.java)**: Implements database operations including storing/getting OTPs, checking cooldown flags, and incrementing failed attempts counters.

---

## Prerequisites
- Java JDK 21 or higher.
- A running Redis server (local or Dockerized).

---

## Build & Install Instructions

The project is configured with a Maven Wrapper (`mvnw`). You can build and install these modules using the terminal:

1. Clone or download the repository.
2. Navigate to the project directory:
   ```bash
   cd OTPVault
   ```
3. Run the clean installation command:
   ```bash
   ./mvnw clean install -DskipTests
   ```
   *This compiles all source files, packages the jars, and registers both `otp-common` and `otp-repository` for local dependency resolution.*
