
package com.vaishno.synkly.controller;

import com.vaishno.synkly.dto.RegisterRequest;
import com.vaishno.synkly.dto.VerifyOtpRequest;

import com.vaishno.synkly.service.RegisterService;
import com.vaishno.synkly.service.VerificationService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegisterService registerService;
    private final VerificationService verificationService;

    public AuthController(
            RegisterService registerService,
            VerificationService verificationService) {

        this.registerService = registerService;
        this.verificationService = verificationService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @Valid @RequestBody RegisterRequest request) {

        try {
            String message = registerService.register(request);

            return ResponseEntity.ok(
                    Map.of("message", message)
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, String>> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request) {

        boolean verified = verificationService.verify(
                request.getEmail(),
                request.getOtp()
        );

        if (verified) {
            return ResponseEntity.ok(
                    Map.of(
                            "message",
                            "Email verified successfully. Your account has been created."
                    )
            );
        }

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "error",
                        "OTP verification failed. It may be incorrect, expired, or invalid."
                ));
    }
}
