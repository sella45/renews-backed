package com.renews.renews_backend.controller.auth;

import com.renews.renews_backend.dto.response.auth.LoginResponseDto;
import com.renews.renews_backend.service.auth.SocialAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse; // ⬅️ 추가 import
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class SocialAuthController {

    private final SocialAuthService socialAuthService;

    @Value("${kakao.auth-uri}")
    private String kakaoAuthUri;
    @Value("${kakao.client-id}")
    private String kakaoClientId;
    @Value("${kakao.redirect-uri}")
    private String kakaoRedirectUri;


    @Value("${naver.auth-uri}")
    private String naverAuthUri;
    @Value("${naver.client-id}")
    private String naverClientId;
    @Value("${naver.redirect-uri}")
    private String naverRedirectUri;

    // ------------------------
    // 1) 카카오 로그인 진입 (Redirect)
    // ------------------------
    @GetMapping("/kakao/login")
    public ResponseEntity<Void> redirectToKakao() {

        String redirectUrl = kakaoAuthUri
                + "?response_type=code"
                + "&client_id=" + kakaoClientId
                + "&redirect_uri=" + kakaoRedirectUri
                + "&prompt=login";

        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(java.net.URI.create(redirectUrl));

        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    // ------------------------
    // 2) 카카오 콜백 → 프론트로 리다이렉트
    // ------------------------
    @GetMapping("/kakao/callback")
    public void kakaoCallback(
            @RequestParam("code") String code,
            HttpServletResponse response
    ) throws IOException {

        // 1) 백엔드에서 카카오 로그인 처리 (DB upsert까지)
        LoginResponseDto dto = socialAuthService.kakaoLogin(code);

        // 2) 프론트로 보낼 URL (지금은 메인 홈으로 보냄)
        //   필요하면 nickname 같은 걸 쿼리파라미터로 넘길 수도 있음
        String redirectUrl = "http://localhost:3000/"
                + "?nickname=" + URLEncoder.encode(dto.getNickname(), StandardCharsets.UTF_8)
                + "&provider=KAKAO";

        // 3) 실제 리다이렉트
        response.sendRedirect(redirectUrl);
    }

    // ------------------------
    // 3) 네이버 로그인 진입 (Redirect)
    // ------------------------
    @GetMapping("/naver/login")
    public ResponseEntity<Void> redirectToNaver() {

        String state = "reNewsState"; // TODO: CSRF 방지용 랜덤값으로 변경하는게 좋음

        String redirectUrl = naverAuthUri
                + "?response_type=code"
                + "&client_id=" + naverClientId
                + "&redirect_uri=" + naverRedirectUri
                + "&state=" + state;

        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(java.net.URI.create(redirectUrl));

        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    // ------------------------
    // 4) 네이버 콜백 → 프론트로 리다이렉트
    // ------------------------
    @GetMapping("/naver/callback")
    public void naverCallback(
            @RequestParam("code") String code,
            @RequestParam("state") String state,
            HttpServletResponse response
    ) throws IOException {

        LoginResponseDto dto = socialAuthService.naverLogin(code, state);

        String redirectUrl = "http://localhost:3000/"
                + "?nickname=" + URLEncoder.encode(dto.getNickname(), StandardCharsets.UTF_8)
                + "&provider=NAVER";

        response.sendRedirect(redirectUrl);
    }
}