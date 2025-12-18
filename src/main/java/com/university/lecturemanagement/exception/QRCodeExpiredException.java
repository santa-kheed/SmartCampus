package com.university.lecturemanagement.exception;

import lombok.Getter;
import java.time.LocalDateTime;

@Getter
public class QRCodeExpiredException extends RuntimeException {
    private final String qrCodeId;
    private final LocalDateTime expiredAt;

    public QRCodeExpiredException(String message, String qrCodeId, LocalDateTime expiredAt) {
        super(message);
        this.qrCodeId = qrCodeId;
        this.expiredAt = expiredAt;
    }
}