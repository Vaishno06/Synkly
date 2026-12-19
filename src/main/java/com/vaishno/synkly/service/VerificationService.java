package com.vaishno.synkly.service;

import com.vaishno.synkly.entity.EmailVerificationOtp;
import com.vaishno.synkly.repository.EmailVerificationOtpRepository;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class VerificationService {

    private final EmailVerificationOtpRepository otpRepository;

    public VerificationService(
            EmailVerificationOtpRepository otpRepository) {
        this.otpRepository = otpRepository;
    }

    public boolean verify(String email, String submittedOtp) {

        Optional<EmailVerificationOtp> optionalOtp =
                otpRepository.findTopByEmailOrderByIdDesc(email);

        if (optionalOtp.isEmpty()) {
            return false;
        }

        EmailVerificationOtp otp = optionalOtp.get();

        return otp.getOtpHash().equals(submittedOtp);
    }
}
