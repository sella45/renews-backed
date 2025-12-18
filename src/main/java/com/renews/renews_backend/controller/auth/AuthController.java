package com.renews.renews_backend.controller.auth;

import com.renews.renews_backend.dto.request.auth.LoginRequestDto;
import com.renews.renews_backend.dto.request.auth.SignupRequestDto;
import com.renews.renews_backend.dto.response.auth.LoginResponseDto;
import com.renews.renews_backend.dto.response.auth.SignupResponseDto;
import com.renews.renews_backend.service.auth.AuthService;
import com.renews.renews_backend.dto.request.auth.EmailSendRequestDto;
import com.renews.renews_backend.dto.request.auth.EmailVerifyRequestDto;
import com.renews.renews_backend.dto.response.auth.EmailSendResponseDto;
import com.renews.renews_backend.dto.response.auth.EmailVerifyResponseDto;
import com.renews.renews_backend.service.auth.EmailVerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;  
    private final EmailVerificationService emailVerificationService; 
    // 인터페이스 타입으로 주입해야 함 (AuthServiceImpl 자동 주입)

    // --------------------
    // 1) 회원가입
    // --------------------
    @PostMapping("/signup")
    public ResponseEntity<SignupResponseDto> signup(
            @Valid @RequestBody SignupRequestDto request
    ) {
        SignupResponseDto response = authService.signup(request);
        return ResponseEntity.ok(response);
    }

    // --------------------
    // 2) 로그인
    // --------------------
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(
            @Valid @RequestBody LoginRequestDto request
    ) {
        LoginResponseDto response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    // --------------------
    // 3) 이메일 인증번호 전송
    // --------------------
    @PostMapping("/email/send-code")
    public ResponseEntity<EmailSendResponseDto> sendEmailCode(
            @Valid @RequestBody EmailSendRequestDto request
    ) {
        EmailSendResponseDto response = emailVerificationService.sendCode(request);
        return ResponseEntity.ok(response);
    }

    // --------------------
    // 4) 이메일 인증번호 검증
    // --------------------
    @PostMapping("/email/verify-code")
    public ResponseEntity<EmailVerifyResponseDto> verifyEmailCode(
            @Valid @RequestBody EmailVerifyRequestDto request
    ) {
        EmailVerifyResponseDto response = emailVerificationService.verifyCode(request);
        return ResponseEntity.ok(response);
    }
}