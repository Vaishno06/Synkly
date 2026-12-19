
package com.vaishno.synkly.service;

import com.vaishno.synkly.entity.EmailVerificationOtp;
import com.vaishno.synkly.entity.PendingRegistration;
import com.vaishno.synkly.entity.User;

import com.vaishno.synkly.repository.EmailVerificationOtpRepository;
import com.vaishno.synkly.repository.PendingRegistrationRepository;
import com.vaishno.synkly.repository.UserRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class VerificationService {

    private final EmailVerificationOtpRepository otpRepository;
    private final PendingRegistrationRepository pendingRepository;
    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public VerificationService(
            EmailVerificationOtpRepository otpRepository,
            PendingRegistrationRepository pendingRepository,
            UserRepository userRepository) {

        this.otpRepository = otpRepository;
        this.pendingRepository = pendingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public boolean verify(String email, String submittedOtp) {

        email = email.trim().toLowerCase();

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
            pendingRepository.deleteByEmail(email);
            return false;
        }

        if (otp.getAttemptCount() >= 2) {
            otpRepository.deleteByEmail(email);
            pendingRepository.deleteByEmail(email);
            return false;
        }

        if (!passwordEncoder.matches(submittedOtp, otp.getOtpHash())) {

            otp.setAttemptCount(otp.getAttemptCount() + 1);

            if (otp.getAttemptCount() >= 2) {
                otpRepository.deleteByEmail(email);
                pendingRepository.deleteByEmail(email);
            } else {
                otpRepository.save(otp);
            }

            return false;
        }

        Optional<PendingRegistration> optionalPending =
                pendingRepository.findByEmail(email);

        if (optionalPending.isEmpty()) {
            otpRepository.deleteByEmail(email);
            pendingRepository.deleteByEmail(email);
            return false;
        }

        PendingRegistration pending = optionalPending.get();

        if (LocalDateTime.now().isAfter(pending.getExpiryTime())) {
            otpRepository.deleteByEmail(email);
            pendingRepository.deleteByEmail(email);
            return false;
        }

        if (userRepository.existsByEmail(email) ||
                userRepository.existsByUsername(pending.getUsername())) {
            throw new IllegalStateException(
                    "Email or username is already registered."
            );
        }

        User user = User.builder()
                .email(pending.getEmail())
                .username(pending.getUsername())
                .password(pending.getPasswordHash())
                .role(com.vaishno.synkly.entity.Role.STUDENT)
                .profileCompleted(false)
                .build();

        userRepository.save(user);

        otpRepository.deleteByEmail(email);
        pendingRepository.deleteByEmail(email);

        return true;
    }
}
