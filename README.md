# OTP Common Module (OTPVault Module 1)

This repository contains the core domain logic, custom validation exceptions, and utility engines for the **OTP Authentication Service**. It is structured as a Maven sub-module (`otp-common`) to enable reusability across different layers and microservices.

## Contents

### 1. Cryptographically Secure OTP Generator
* **[OtpGenerator.java](otp-common/src/main/java/com/example/otp/common/util/OtpGenerator.java)**: Generates numeric One-Time Passwords (OTP) of length 6 using `java.security.SecureRandom`. It guarantees cryptographic randomness suitable for production environments.

### 2. Custom Business Flow Exceptions
Includes a set of standard domain exceptions located under `com.example.otp.common.exception`:
* **`OtpException`**: The base runtime exception for all OTP-related operations.
* **`OtpSpamException`**: Thrown when a request for a new OTP violates the 60-second cooldown rate limit.
* **`OtpExpiredException`**: Thrown when the provided OTP is missing or expired in the database.
* **`OtpBlockedException`**: Thrown when an email is locked out due to exceeding maximum failed verification attempts (3).
* **`OtpInvalidException`**: Thrown when the user inputs an incorrect OTP code, detailing remaining attempts.

---

## Prerequisites
- Java JDK 21 or higher installed on your system.

---

## Build & Install Instructions

The project is configured with a Maven Wrapper (`mvnw`). You can build and install this module directly to your local Maven repository (`.m2/repository`) using these terminal commands:

1. Clone or download the repository.
2. In your terminal, navigate to the project directory:
   ```bash
   cd OTPVault
   ```
3. Run the clean installation command:
   ```bash
   ./mvnw clean install
   ```
   *This compiles all source files, runs the packaging cycle, and registers the `otp-common` jar for local dependency resolution.*
