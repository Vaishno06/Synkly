
package com.vaishno.synkly.service;

import com.vaishno.synkly.entity.EmailVerificationOtp;
import com.vaishno.synkly.repository.EmailVerificationOtpRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class VerificationService {

    private final EmailVerificationOtpRepository otpRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public VerificationService(
            EmailVerificationOtpRepository otpRepository) {
        this.otpRepository = otpRepository;
    }

    @Transactional
    public boolean verify(String email, String submittedOtp) {

        Optional<EmailVerificationOtp> optionalOtp =
                otpRepository.findTopByEmailOrderByIdDesc(email);

        if (optionalOtp.isEmpty()) {
            return false;
        }

        EmailVerificationOtp otp = optionalOtp.get();

        if (Boolean.TRUE.equals(otp.getVerified())) {
            return false;
        }

        if (LocalDateTime.now().isAfter(otp.getExpiryTime())) {
            otpRepository.deleteByEmail(email);
            return false;
        }

        if (otp.getAttemptCount() >= 2) {
            otpRepository.deleteByEmail(email);
            return false;
        }

        if (passwordEncoder.matches(
                submittedOtp,
                otp.getOtpHash())) {

            otp.setVerified(true);
            otpRepository.save(otp);
            return true;
        }

        otp.setAttemptCount(otp.getAttemptCount() + 1);

        if (otp.getAttemptCount() >= 2) {
            otpRepository.deleteByEmail(email);
        } else {
            otpRepository.save(otp);
        }

        return false;
    }
}
