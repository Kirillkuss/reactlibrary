package com.react.reactlibrary.security.google;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorConfig;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.warrenstrange.googleauth.GoogleAuthenticatorQRGenerator;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class GoogleAuthenticationService {

    private static final String ISSUER = "library";
    private final GoogleAuthenticator googleAuthenticator;

    public GoogleAuthenticationService() {
        GoogleAuthenticatorConfig config = new GoogleAuthenticatorConfig.GoogleAuthenticatorConfigBuilder().build();
        this.googleAuthenticator = new GoogleAuthenticator(config);
    }

    // Generate a new TOTP key - реактивный
    public Mono<String> generateKey() {
        return Mono.fromCallable(() -> {
                    GoogleAuthenticatorKey key = googleAuthenticator.createCredentials();
                    return key.getKey();
                })
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(e -> Mono.error(new RuntimeException("Failed to generate TOTP key", e)));
    }

    // Validate the TOTP code - реактивный
    public Mono<Boolean> isValid(String secret, int code) {
        return Mono.fromCallable(() -> googleAuthenticator.authorize(secret, code))
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(e -> {
                    // Логируем ошибку и возвращаем false
                    System.err.println("TOTP validation error: " + e.getMessage());
                    return Mono.just(false);
                });
    }

    // Generate a QR code URL for Google Authenticator - реактивный
    public Mono<BufferedImage> generateQRImage(String secret, String username) {
        return Mono.fromCallable(() -> {
                    String url = GoogleAuthenticatorQRGenerator.getOtpAuthTotpURL(
                            ISSUER,
                            username,
                            new GoogleAuthenticatorKey.Builder(secret).build());
                    return generateQRImageInternal(url);
                })
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(e -> Mono.error(new RuntimeException("Failed to generate QR code", e)));
    }

    // Generate a QR code image - внутренний синхронный метод
    private BufferedImage generateQRImageInternal(String qrCodeText) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            Map<EncodeHintType, Object> hintMap = new HashMap<>();
            hintMap.put(EncodeHintType.CHARACTER_SET, "UTF-8");

            BitMatrix bitMatrix = qrCodeWriter.encode(qrCodeText, BarcodeFormat.QR_CODE, 200, 200, hintMap);
            return MatrixToImageWriter.toBufferedImage(bitMatrix);

        } catch (WriterException e) {
            throw new RuntimeException("Failed to generate QR code image", e);
        }
    }

    // Дополнительный метод для генерации Base64 строки QR кода
    public Mono<String> generateQRCodeBase64(String secret, String username) {
        return generateQRImage(secret, username)
                .flatMap(image -> Mono.fromCallable(() -> {
                    // Конвертируем BufferedImage в Base64
                    // Здесь нужна дополнительная логика конвертации
                    return convertImageToBase64(image);
                }))
                .subscribeOn(Schedulers.boundedElastic());
    }

    private String convertImageToBase64(BufferedImage image) {
        // Реализация конвертации в Base64
        // Например, используя javax.imageio.ImageIO
        try {
            java.io.ByteArrayOutputStream os = new java.io.ByteArrayOutputStream();
            javax.imageio.ImageIO.write(image, "PNG", os);
            byte[] imageBytes = os.toByteArray();
            return java.util.Base64.getEncoder().encodeToString(imageBytes);
        } catch (java.io.IOException e) {
            throw new RuntimeException("Failed to convert image to Base64", e);
        }
    }

    // Альтернативная версия с возвратом byte[] для реактивных контроллеров
    public Mono<byte[]> generateQRCodeBytes(String secret, String username) {
        return generateQRImage(secret, username)
                .flatMap(image -> Mono.fromCallable(() -> {
                    java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                    javax.imageio.ImageIO.write(image, "PNG", baos);
                    return baos.toByteArray();
                }))
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(e -> Mono.error(new RuntimeException("Failed to generate QR code bytes", e)));
    }
}