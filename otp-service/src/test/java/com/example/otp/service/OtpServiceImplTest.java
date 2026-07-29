package com.example.otp.service;

import com.example.otp.common.exception.*;
import com.example.otp.repository.repository.OtpRepository;
import com.example.otp.service.service.OtpServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OtpServiceImplTest {

    private FakeOtpRepository fakeOtpRepository;
    private OtpServiceImpl otpService;

    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_OTP = "123456";

    @BeforeEach
    void setUp() {
        fakeOtpRepository = new FakeOtpRepository();
        otpService = new OtpServiceImpl(fakeOtpRepository);
    }

    @Test
    void sendOtp_Success() {
        // Arrange
        fakeOtpRepository.hasCooldownValue = false;

        // Act
        String otp = otpService.sendOtp(TEST_EMAIL);

        // Assert
        assertNotNull(otp);
        assertEquals(6, otp.length());
        assertEquals(otp, fakeOtpRepository.savedOtp);
        assertTrue(fakeOtpRepository.cooldownSet);
        assertTrue(fakeOtpRepository.failedAttemptsDeleted);
    }

    @Test
    void sendOtp_ThrowsOtpSpamException_WhenCooldownActive() {
        // Arrange
        fakeOtpRepository.hasCooldownValue = true;

        // Act & Assert
        assertThrows(OtpSpamException.class, () -> otpService.sendOtp(TEST_EMAIL));
        assertNull(fakeOtpRepository.savedOtp);
    }

    @Test
    void verifyOtp_Success() {
        // Arrange
        fakeOtpRepository.failedAttemptsValue = 0;
        fakeOtpRepository.storedOtpValue = TEST_OTP;

        // Act
        boolean result = otpService.verifyOtp(TEST_EMAIL, TEST_OTP);

        // Assert
        assertTrue(result);
        assertTrue(fakeOtpRepository.otpDeleted);
        assertTrue(fakeOtpRepository.failedAttemptsDeleted);
    }

    @Test
    void verifyOtp_ThrowsOtpBlockedException_WhenAlreadyBlocked() {
        // Arrange
        fakeOtpRepository.failedAttemptsValue = 3;

        // Act & Assert
        assertThrows(OtpBlockedException.class, () -> otpService.verifyOtp(TEST_EMAIL, TEST_OTP));
    }

    @Test
    void verifyOtp_ThrowsOtpExpiredException_WhenOtpNotFound() {
        // Arrange
        fakeOtpRepository.failedAttemptsValue = 0;
        fakeOtpRepository.storedOtpValue = null;

        // Act & Assert
        assertThrows(OtpExpiredException.class, () -> otpService.verifyOtp(TEST_EMAIL, TEST_OTP));
    }

    @Test
    void verifyOtp_ThrowsOtpInvalidException_OnWrongOtp() {
        // Arrange
        fakeOtpRepository.failedAttemptsValue = 0;
        fakeOtpRepository.storedOtpValue = TEST_OTP;
        fakeOtpRepository.incrementResult = 1L;

        // Act & Assert
        assertThrows(OtpInvalidException.class, () -> otpService.verifyOtp(TEST_EMAIL, "wrong_otp"));
        assertFalse(fakeOtpRepository.otpDeleted);
    }

    @Test
    void verifyOtp_ThrowsOtpBlockedException_OnThirdWrongOtp() {
        // Arrange
        fakeOtpRepository.failedAttemptsValue = 2;
        fakeOtpRepository.storedOtpValue = TEST_OTP;
        fakeOtpRepository.incrementResult = 3L;

        // Act & Assert
        assertThrows(OtpBlockedException.class, () -> otpService.verifyOtp(TEST_EMAIL, "wrong_otp"));
    }

    @Test
    void resendOtp_Success() {
        // Arrange
        fakeOtpRepository.hasCooldownValue = false;

        // Act
        String newOtp = otpService.resendOtp(TEST_EMAIL);

        // Assert
        assertNotNull(newOtp);
        assertEquals(6, newOtp.length());
        assertEquals(newOtp, fakeOtpRepository.savedOtp);
        assertTrue(fakeOtpRepository.cooldownSet);
        assertTrue(fakeOtpRepository.failedAttemptsDeleted);
    }

    /**
     * Fake repository implementation to bypass Mockito JVM-inlining issues on JDK 26.
     */
    private static class FakeOtpRepository extends OtpRepository {

        boolean hasCooldownValue;
        String storedOtpValue;
        int failedAttemptsValue;
        long incrementResult;

        String savedOtp;
        boolean cooldownSet;
        boolean failedAttemptsDeleted;
        boolean otpDeleted;

        public FakeOtpRepository() {
            super(null);
        }

        @Override
        public void saveOtp(String email, String otp) {
            this.savedOtp = otp;
        }

        @Override
        public String getOtp(String email) {
            return storedOtpValue;
        }

        @Override
        public void deleteOtp(String email) {
            this.otpDeleted = true;
        }

        @Override
        public boolean hasCooldown(String email) {
            return hasCooldownValue;
        }

        @Override
        public void setCooldown(String email) {
            this.cooldownSet = true;
        }

        @Override
        public int getFailedAttempts(String email) {
            return failedAttemptsValue;
        }

        @Override
        public long incrementFailedAttempts(String email) {
            return incrementResult;
        }

        @Override
        public void deleteFailedAttempts(String email) {
            this.failedAttemptsDeleted = true;
        }
    }
}
