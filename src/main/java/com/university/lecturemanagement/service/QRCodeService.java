package com.university.lecturemanagement.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.university.lecturemanagement.model.AttendanceQRCode;
import com.university.lecturemanagement.model.LectureSchedule;
import com.university.lecturemanagement.repository.AttendanceQRCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class QRCodeService {

    private final AttendanceQRCodeRepository qrCodeRepository;

    @Value("${qr.code.expiration-minutes:5}")
    private int expirationMinutes;

    private static final String AES_KEY = "UniversityLectureMgmt2024";

    public AttendanceQRCode generateQRCode(LectureSchedule schedule) {
        qrCodeRepository.findByLectureScheduleAndIsActiveTrue(schedule)
                .forEach(qrCode -> {
                    qrCode.setActive(false);
                    qrCodeRepository.save(qrCode);
                });

        AttendanceQRCode qrCode = new AttendanceQRCode();
        qrCode.setLectureSchedule(schedule);
        qrCode.setVenueLatitude(schedule.getVenue().getLatitude());
        qrCode.setVenueLongitude(schedule.getVenue().getLongitude());
        qrCode.setExpiresAt(LocalDateTime.now().plusMinutes(expirationMinutes));

        String data = String.format("%s|%s|%s|%s",
                schedule.getId(),
                schedule.getCourse().getCourseCode(),
                schedule.getVenue().getId(),
                LocalDateTime.now().toString());

        qrCode.setEncryptedData(encryptData(data));

        return qrCodeRepository.save(qrCode);
    }

    public BufferedImage generateQRCodeImage(AttendanceQRCode qrCode) throws WriterException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 1);

        String qrData = String.format("%s|%s|%s",
                qrCode.getQrCodeId(),
                qrCode.getEncryptedData(),
                qrCode.getExpiresAt().toString());

        BitMatrix bitMatrix = qrCodeWriter.encode(
                qrData,
                BarcodeFormat.QR_CODE,
                300, 300, hints);

        return MatrixToImageWriter.toBufferedImage(bitMatrix);
    }

    public boolean verifyQRCode(String qrCodeId, String encryptedData) {
        AttendanceQRCode qrCode = qrCodeRepository.findByQrCodeId(qrCodeId)
                .orElseThrow(() -> new RuntimeException("Invalid QR code"));

        if (!qrCode.isActive()) {
            return false;
        }

        if (qrCode.getExpiresAt().isBefore(LocalDateTime.now())) {
            qrCode.setActive(false);
            qrCodeRepository.save(qrCode);
            return false;
        }

        return qrCode.getEncryptedData().equals(encryptedData);
    }

    public boolean verifyLocation(AttendanceQRCode qrCode,
                                  double studentLat,
                                  double studentLon,
                                  @Value("${location.verification.radius-meters:50}") int radiusMeters) {
        double distance = calculateDistance(
                qrCode.getVenueLatitude(),
                qrCode.getVenueLongitude(),
                studentLat,
                studentLon
        );

        return distance <= radiusMeters;
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371000;

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    private String encryptData(String data) {
        try {
            SecretKeySpec secretKey = new SecretKeySpec(AES_KEY.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encryptedBytes = cipher.doFinal(data.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to encrypt QR code data", e);
        }
    }

    public String decryptData(String encryptedData) {
        try {
            SecretKeySpec secretKey = new SecretKeySpec(AES_KEY.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
            return new String(decryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt QR code data", e);
        }
    }

    @Scheduled(fixedRate = 30000)
    public void cleanupExpiredQRCodes() {
        LocalDateTime now = LocalDateTime.now();
        qrCodeRepository.findByExpiresAtBeforeAndIsActiveTrue(now)
                .forEach(qrCode -> {
                    qrCode.setActive(false);
                    qrCodeRepository.save(qrCode);
                });
    }
}