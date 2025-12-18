package com.renews.renews_backend.service.auth;

import com.renews.renews_backend.dto.request.auth.LoginRequestDto;
import com.renews.renews_backend.dto.request.auth.SignupRequestDto;
import com.renews.renews_backend.dto.response.auth.LoginResponseDto;
import com.renews.renews_backend.dto.response.auth.SignupResponseDto;

public interface AuthService {

    SignupResponseDto signup(SignupRequestDto request);  // 회원가입

    LoginResponseDto login(LoginRequestDto request);     // 로그인
}