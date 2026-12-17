package com.vaishno.synkly.repository;

import com.vaishno.synkly.entity.EmailVerificationOtp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailVerificationOtpRepository
        extends JpaRepository<EmailVerificationOtp, Long> {

    Optional<EmailVerificationOtp> findTopByEmailOrderByIdDesc(String email);

    void deleteByEmail(String email);
}
