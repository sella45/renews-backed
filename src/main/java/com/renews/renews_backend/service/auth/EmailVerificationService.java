package com.renews.renews_backend.service.auth;

import com.renews.renews_backend.dto.request.auth.EmailSendRequestDto;
import com.renews.renews_backend.dto.request.auth.EmailVerifyRequestDto;
import com.renews.renews_backend.dto.response.auth.EmailSendResponseDto;
import com.renews.renews_backend.dto.response.auth.EmailVerifyResponseDto;

public interface EmailVerificationService {

    EmailSendResponseDto sendCode(EmailSendRequestDto request);

    EmailVerifyResponseDto verifyCode(EmailVerifyRequestDto request);
}