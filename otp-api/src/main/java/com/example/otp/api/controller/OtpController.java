package com.example.otp.api.controller;

import com.example.otp.api.dto.OtpResponse;
import com.example.otp.api.dto.OtpSendRequest;
import com.example.otp.api.dto.OtpVerifyRequest;
import com.example.otp.service.service.OtpService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST Controller for managing OTP actions.
 */
@RestController
@RequestMapping("/api/otp")
@Tag(name = "OTP Authentication", description = "Endpoints for generating, verifying, and resending OTPs")
public class OtpController {

    private static final Logger log = LoggerFactory.getLogger(OtpController.class);

    private final OtpService otpService;

    /**
     * Constructor-based dependency injection.
     *
     * @param otpService the OtpService bean
     */
    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/send")
    @Operation(summary = "Generate and send a new OTP", description = "Generates a 6-digit secure random OTP and sets a 60-second request cooldown for the email address.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OTP generated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload"),
            @ApiResponse(responseCode = "429", description = "Request rate limit (cooldown) active",
                    content = @Content(schema = @Schema(implementation = OtpResponse.class)))
    })
    public ResponseEntity<OtpResponse<Map<String, String>>> sendOtp(@Valid @RequestBody OtpSendRequest request) {
        log.info("REST request to send OTP to email: {}", request.getEmail());
        String otp = otpService.sendOtp(request.getEmail());
        
        // Return OTP in the payload for demonstration purposes (in real environments, this would be sent out-of-band)
        Map<String, String> data = Map.of("otp", otp, "notice", "In production, this OTP is sent to your email.");
        return ResponseEntity.ok(OtpResponse.of(HttpStatus.OK.value(), "OTP sent successfully", data));
    }

    @PostMapping("/verify")
    @Operation(summary = "Verify user OTP", description = "Verifies the code against the stored OTP in Redis. Allows up to 3 failed attempts before locking the email.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OTP verified successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid OTP or request validation failed"),
            @ApiResponse(responseCode = "403", description = "Too many failures; verification blocked",
                    content = @Content(schema = @Schema(implementation = OtpResponse.class))),
            @ApiResponse(responseCode = "404", description = "OTP expired or does not exist",
                    content = @Content(schema = @Schema(implementation = OtpResponse.class)))
    })
    public ResponseEntity<OtpResponse<Void>> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        log.info("REST request to verify OTP for email: {}", request.getEmail());
        otpService.verifyOtp(request.getEmail(), request.getOtp());
        return ResponseEntity.ok(OtpResponse.success("OTP verified successfully"));
    }

    @PostMapping("/resend")
    @Operation(summary = "Resend a new OTP", description = "Overwrites any existing active OTP, resets the 5-minute TTL, and restarts the 60-second cooldown.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OTP resent successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload"),
            @ApiResponse(responseCode = "429", description = "Request rate limit (cooldown) active",
                    content = @Content(schema = @Schema(implementation = OtpResponse.class)))
    })
    public ResponseEntity<OtpResponse<Map<String, String>>> resendOtp(@Valid @RequestBody OtpSendRequest request) {
        log.info("REST request to resend OTP to email: {}", request.getEmail());
        String otp = otpService.resendOtp(request.getEmail());
        
        Map<String, String> data = Map.of("otp", otp, "notice", "In production, this OTP is sent to your email.");
        return ResponseEntity.ok(OtpResponse.of(HttpStatus.OK.value(), "OTP resent successfully", data));
    }
}
