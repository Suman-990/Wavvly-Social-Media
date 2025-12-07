package com.social_media.backend.services;

import com.social_media.backend.models.Otp;
import com.social_media.backend.repository.OtpRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpRepository otpRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${brevo.api-key}")
    private String apiKey;

    @Value("${brevo.from-email:wavvlyofficial@gmail.com}")
    private String fromEmail;

    private final Random random = new Random();

    public String generateOtp() {
        return String.format("%06d", random.nextInt(999999));
    }

    public void sendOtp(String email) {
        otpRepository.deleteByEmail(email);

        String code = generateOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(5);

        Otp otp = Otp.builder()
                .email(email)
                .code(code)
                .expiresAt(expiresAt)
                .used(false)
                .build();
        otpRepository.save(otp);

        // Brevo API v3 payload
        Map<String, Object> body = Map.of(
                "sender", Map.of("name", "Wavvly", "email", fromEmail),
                "to", java.util.List.of(Map.of("email", email)),
                "subject", "Your Wavvly Verification Code",
                "htmlContent", """
                <div style="font-family: Arial; text-align: center; padding: 20px;">
                    <h2>Your verification code is</h2>
                    <h1 style="font-size: 48px; letter-spacing: 10px; color: #6e44ff;">%s</h1>
                    <p>It expires in 5 minutes.</p>
                </div>
                """.formatted(code),
                "textContent", "Your code: " + code + "\nExpires in 5 minutes."
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("api-key", apiKey);
        headers.set("accept", "application/json");

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(
                    "https://api.brevo.com/v3/smtp/email", request, String.class);
            if (response.getStatusCode() == HttpStatus.CREATED) {
                System.out.println("OTP sent successfully to " + email);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to send OTP email", e);
        }
    }

    public boolean verifyOtp(String email, String code) {
        return otpRepository.findByEmailAndCodeAndUsedFalseAndExpiresAtAfter(email, code, LocalDateTime.now())
                .map(otp -> {
                    otp.setUsed(true);
                    otpRepository.save(otp);
                    return true;
                }).orElse(false);
    }
}