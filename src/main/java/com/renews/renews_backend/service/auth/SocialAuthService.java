package com.renews.renews_backend.service.auth;

import com.renews.renews_backend.dto.response.auth.LoginResponseDto;

public interface SocialAuthService {

    LoginResponseDto kakaoLogin(String code);

    LoginResponseDto naverLogin(String code, String state);
}