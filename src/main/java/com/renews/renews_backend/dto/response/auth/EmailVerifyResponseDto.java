package com.renews.renews_backend.dto.response.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EmailVerifyResponseDto {

    private boolean success;
    private String message;
}