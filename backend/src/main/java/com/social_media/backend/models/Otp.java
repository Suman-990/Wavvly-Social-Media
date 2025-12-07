package com.social_media.backend.models;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@Document("otps")
public class Otp {
    @Id
    private String id;
    private String email;
    private String code;
    private LocalDateTime expiresAt;
    private boolean used;
}
