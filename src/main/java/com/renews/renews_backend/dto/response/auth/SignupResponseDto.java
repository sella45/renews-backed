package com.renews.renews_backend.dto.response.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SignupResponseDto {

    private Long id;          // 생성된 유저 ID
    private String email;     // 이메일
    private String nickname;  // 닉네임
}