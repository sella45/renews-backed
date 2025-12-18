package com.renews.renews_backend.service.auth.impl;

import com.renews.renews_backend.service.auth.AuthService; 
import com.renews.renews_backend.dto.request.auth.LoginRequestDto;
import com.renews.renews_backend.dto.request.auth.SignupRequestDto;
import com.renews.renews_backend.dto.response.auth.LoginResponseDto;
import com.renews.renews_backend.dto.response.auth.SignupResponseDto;
import com.renews.renews_backend.entity.UserEntity;
import com.renews.renews_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public SignupResponseDto signup(SignupRequestDto request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이미 가입된 이메일입니다.");
        }

        if (userRepository.existsByNickname(request.getNickname())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이미 사용 중인 닉네임입니다.");
        }

        String encodedPw = passwordEncoder.encode(request.getPassword());

        UserEntity user = UserEntity.builder()
                .email(request.getEmail())
                .password(encodedPw)
                .nickname(request.getNickname())
                .status("ACTIVE")
                .provider("LOCAL")
                .role("ROLE_USER")
                .build();

        UserEntity saved = userRepository.save(user);

        return new SignupResponseDto(
                saved.getId(),
                saved.getEmail(),
                saved.getNickname()
        );
    }

    @Override
    public LoginResponseDto login(LoginRequestDto request) {

        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.BAD_REQUEST, "이메일 또는 비밀번호 오류")
                );

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이메일 또는 비밀번호 오류");
        }

        user.updateLastLoginAt(java.time.LocalDateTime.now());
        userRepository.save(user);

        return new LoginResponseDto(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                "로그인 성공"
        );
    }
}