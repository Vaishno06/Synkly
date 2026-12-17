
package com.vaishno.synkly.service;

import com.vaishno.synkly.dto.RegisterRequest;
import com.vaishno.synkly.entity.PendingRegistration;
import com.vaishno.synkly.repository.PendingRegistrationRepository;
import com.vaishno.synkly.repository.UserRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RegisterService {

    private final UserRepository userRepository;
    private final PendingRegistrationRepository pendingRepository;
    private final OtpService otpService;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public RegisterService(
            UserRepository userRepository,
            PendingRegistrationRepository pendingRepository,
            OtpService otpService) {

        this.userRepository = userRepository;
        this.pendingRepository = pendingRepository;
        this.otpService = otpService;
    }

    @Transactional
    public String register(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();
        String username = request.getUsername().trim();

        // Check whether the passwords match
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException(
                    "Password and confirm password do not match."
            );
        }


        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "This email is already registered."
            );
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "This username is already taken."
            );
        }


        LocalDateTime now = LocalDateTime.now();

        PendingRegistration existingEmail =
                pendingRepository.findByEmail(email).orElse(null);

        PendingRegistration existingUsername =
                pendingRepository.findByUsername(username).orElse(null);

        if (existingEmail != null &&
                existingEmail.getExpiryTime().isAfter(now)) {
            throw new IllegalArgumentException(
                    "Registration already pending for this email."
            );
        }

        if (existingUsername != null &&
                existingUsername.getExpiryTime().isAfter(now)) {
            throw new IllegalArgumentException(
                    "This username has a pending registration."
            );
        }

        if (existingEmail != null) {
            pendingRepository.delete(existingEmail);
        }

        if (existingUsername != null &&
                !existingUsername.getId().equals(
                        existingEmail != null ? existingEmail.getId() : null)) {
            pendingRepository.delete(existingUsername);
        }

        String passwordHash =
                passwordEncoder.encode(request.getPassword());

        PendingRegistration pending = PendingRegistration.builder()
                .email(email)
                .username(username)
                .passwordHash(passwordHash)
                .expiryTime(now.plusSeconds(90))
                .build();

        pendingRepository.save(pending);


        otpService.generateAndSendOtp(email);

        return "Registration initiated. Please verify your email using the OTP.";
    }
}
