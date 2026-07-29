package com.example.otp.api.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Standardized API response envelope.
 *
 * @param <T> type of data payload
 */
public class OtpResponse<T> {

    private String timestamp;
    private int status;
    private String message;
    private T data;

    public OtpResponse() {
    }

    public OtpResponse(String timestamp, int status, String message, T data) {
        this.timestamp = timestamp;
        this.status = status;
        this.message = message;
        this.data = data;
    }

    /**
     * Factory method to create a response with default timestamp.
     */
    public static <T> OtpResponse<T> of(int status, String message, T data) {
        return new OtpResponse<>(
                LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME),
                status,
                message,
                data
        );
    }

    /**
     * Factory method for success responses without data.
     */
    public static OtpResponse<Void> success(String message) {
        return of(200, message, null);
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
