package com.renews.renews_backend.dto.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class EmailVerifyRequestDto {

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String code;  // 사용자가 입력한 인증번호
}