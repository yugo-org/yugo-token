package com.yugo.token.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class QrCodeGenerator {

    @Value("${qrcode.output-dir:/tmp/qrcodes}")
    private String qrCodeOutputDir;

    public String generateDeviceQr(String deviceId, String publicKey) {
        try {
            String content = String.format("yugo://device/%s?key=%s", deviceId, publicKey);
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, 200, 200);

            Path dirPath = Paths.get(qrCodeOutputDir);
            Files.createDirectories(dirPath); // Ensure directory exists

            String path = String.format("%s/device_%s.png", qrCodeOutputDir, deviceId);
            MatrixToImageWriter.writeToPath(matrix, "PNG", Paths.get(path));

            return "/qrcodes/" + deviceId + ".png";
        } catch (Exception e) {
            throw new RuntimeException("QR generation failed", e);
        }
    }
}