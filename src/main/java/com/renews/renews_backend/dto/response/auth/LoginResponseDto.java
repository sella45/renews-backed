package com.renews.renews_backend.dto.response.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponseDto {

    private Long userId;      // 유저 ID
    private String email;     // 이메일
    private String nickname;  // 닉네임
    private String message;   // "로그인 성공" 등
}