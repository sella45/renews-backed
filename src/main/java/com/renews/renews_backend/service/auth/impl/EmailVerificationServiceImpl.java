package com.renews.renews_backend.service.auth.impl;

import com.renews.renews_backend.service.auth.EmailVerificationService;
import com.renews.renews_backend.dto.request.auth.EmailSendRequestDto;
import com.renews.renews_backend.dto.request.auth.EmailVerifyRequestDto;
import com.renews.renews_backend.dto.response.auth.EmailSendResponseDto;
import com.renews.renews_backend.dto.response.auth.EmailVerifyResponseDto;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private final JavaMailSender mailSender;

    // application.properties 의 spring.mail.username
    @Value("${spring.mail.username}")
    private String fromEmail;

    // 메모리에 이메일별 인증정보 저장 (실서비스면 Redis 사용 권장)
    private final Map<String, CodeInfo> codeStore = new ConcurrentHashMap<>();

    private static final int EXPIRE_MINUTES = 5;  // 인증번호 유효 시간 (5분)

    private static class CodeInfo {
        private final String code;
        private final LocalDateTime expireAt;

        private CodeInfo(String code, LocalDateTime expireAt) {
            this.code = code;
            this.expireAt = expireAt;
        }

        public String getCode() {
        return code;
        }

        public LocalDateTime getExpireAt() {
        return expireAt;
        }
    }

    @Override
    public EmailSendResponseDto sendCode(EmailSendRequestDto request) {

        String email = request.getEmail();

        // 6자리 랜덤 숫자 생성
        String code = String.format("%06d", new Random().nextInt(1_000_000));

        // 메모리에 저장 (만료 시간 포함)
        CodeInfo info = new CodeInfo(code, LocalDateTime.now().plusMinutes(EXPIRE_MINUTES));
        codeStore.put(email, info);

        // 메일 전송
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setFrom(fromEmail);
        message.setSubject("[Re:News] 이메일 인증번호 안내");
        message.setText("Re:News 이메일 인증번호는 [" + code + "] 입니다.\n"
                + EXPIRE_MINUTES + "분 내에 입력해주세요.");

        mailSender.send(message);

        return new EmailSendResponseDto(true, "인증번호가 이메일로 전송되었습니다.");
    }

    @Override
    public EmailVerifyResponseDto verifyCode(EmailVerifyRequestDto request) {

        String email = request.getEmail();
        String inputCode = request.getCode();

        CodeInfo info = codeStore.get(email);

        if (info == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "인증번호를 먼저 요청해주세요.");
        }

        if (info.getExpireAt().isBefore(LocalDateTime.now())) {
            codeStore.remove(email); // 만료된 코드는 제거
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "인증번호가 만료되었습니다.");
        }

        if (!info.getCode().equals(inputCode)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "인증번호가 일치하지 않습니다.");
        }

        // 성공 시 한 번 사용 후 제거
        codeStore.remove(email);

        return new EmailVerifyResponseDto(true, "이메일 인증이 완료되었습니다.");
    }
}