
package com.vaishno.synkly.service;

import com.vaishno.synkly.entity.EmailVerificationOtp;
import com.vaishno.synkly.repository.EmailVerificationOtpRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class OtpService {

    private final EmailVerificationOtpRepository otpRepository;
    private final EmailService emailService;
    private final BCryptPasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    public OtpService(
            EmailVerificationOtpRepository otpRepository,
            EmailService emailService) {

        this.otpRepository = otpRepository;
        this.emailService = emailService;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Transactional
    public void generateAndSendOtp(String email) {

        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        String otpHash = passwordEncoder.encode(otp);

        otpRepository.deleteByEmail(email);

        EmailVerificationOtp otpRecord = EmailVerificationOtp.builder()
                .email(email)
                .otpHash(otpHash)
                .expiryTime(LocalDateTime.now().plusSeconds(90))
                .verified(false)
                .attemptCount(0)
                .build();

        otpRepository.save(otpRecord);

        emailService.sendOtpEmail(email, otp);
    }

    @Transactional
    public boolean verifyOtp(String email, String submittedOtp) {

        Optional<EmailVerificationOtp> optionalOtp =
                otpRepository.findTopByEmailOrderByIdDesc(email);

        if (optionalOtp.isEmpty()) {
            return false;
        }

        EmailVerificationOtp otpRecord = optionalOtp.get();

        if (Boolean.TRUE.equals(otpRecord.getVerified())) {
            return false;
        }

        if (LocalDateTime.now().isAfter(otpRecord.getExpiryTime())) {
            otpRepository.deleteByEmail(email);
            return false;
        }

        if (otpRecord.getAttemptCount() >= 2) {
            otpRepository.deleteByEmail(email);
            return false;
        }

        if (passwordEncoder.matches(
                submittedOtp,
                otpRecord.getOtpHash())) {

            otpRecord.setVerified(true);
            otpRepository.save(otpRecord);
            return true;
        }

        otpRecord.setAttemptCount(
                otpRecord.getAttemptCount() + 1
        );

        if (otpRecord.getAttemptCount() >= 2) {
            otpRepository.deleteByEmail(email);
        } else {
            otpRepository.save(otpRecord);
        }

        return false;
    }
}
