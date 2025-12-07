package com.social_media.backend.repository;

import com.social_media.backend.models.Otp;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OtpRepository extends MongoRepository<Otp,String> {
    Optional<Otp> findByEmailAndCodeAndUsedFalseAndExpiresAtAfter(String email, String code, LocalDateTime now);
    void deleteByEmail(String email);
}
