package com.renews.renews_backend.service.auth.impl;

import com.renews.renews_backend.service.auth.SocialAuthService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.renews.renews_backend.dto.response.auth.LoginResponseDto;
import com.renews.renews_backend.entity.UserEntity;
import com.renews.renews_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SocialAuthServiceImpl implements SocialAuthService {

    private final RestTemplate restTemplate; // 소셜 HTTP 요청용
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Kakao 설정
    @Value("${kakao.client-id}")
    private String kakaoClientId;

    // ⚠️ 새로 추가: client-secret (없으면 빈 값으로 들어가게 기본값 처리)
    @Value("${kakao.client-secret:}")
    private String kakaoClientSecret;

    @Value("${kakao.redirect-uri}")
    private String kakaoRedirectUri;

    @Value("${kakao.token-uri}")
    private String kakaoTokenUri;

    @Value("${kakao.user-info-uri}")
    private String kakaoUserInfoUri;

    // Naver 설정
    @Value("${naver.client-id}")
    private String naverClientId;

    @Value("${naver.client-secret}")
    private String naverClientSecret;

    @Value("${naver.redirect-uri}")
    private String naverRedirectUri;

    @Value("${naver.token-uri}")
    private String naverTokenUri;

    @Value("${naver.user-info-uri}")
    private String naverUserInfoUri;

    // -----------------------------
    // Kakao 로그인
    // -----------------------------
    @Override
    public LoginResponseDto kakaoLogin(String code) {
        try {
            String accessToken = getKakaoAccessToken(code);          // 1) 토큰 발급
            KakaoUserInfo kakaoUser = getKakaoUserInfo(accessToken); // 2) 유저 정보

            String email = kakaoUser.email();
            String nickname = kakaoUser.nickname();

            if (email == null || email.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "카카오 계정에 이메일 정보가 없습니다.");
            }

            UserEntity user = upsertSocialUser(email, nickname, "KAKAO");

            return new LoginResponseDto(
                    user.getId(),
                    user.getEmail(),
                    user.getNickname(),
                    "카카오 로그인 성공"
            );
        } catch (Exception e) {
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "카카오 로그인 실패: " + e.getMessage());
        }
    }

    // -----------------------------
    // Naver 로그인
    // -----------------------------
    @Override
    public LoginResponseDto naverLogin(String code, String state) {
        try {
            String accessToken = getNaverAccessToken(code, state);
            NaverUserInfo naverUser = getNaverUserInfo(accessToken);

            String email = naverUser.email();
            String nickname = naverUser.nickname();

            if (email == null || email.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "네이버 계정에 이메일 정보가 없습니다.");
            }

            UserEntity user = upsertSocialUser(email, nickname, "NAVER");

            return new LoginResponseDto(
                    user.getId(),
                    user.getEmail(),
                    user.getNickname(),
                    "네이버 로그인 성공"
            );
        } catch (Exception e) {
            e.printStackTrace();
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "네이버 로그인 실패: " + e.getMessage());
        }
    }

    // -----------------------------
    // Kakao 토큰 요청
    // -----------------------------
    private String getKakaoAccessToken(String code) throws Exception {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        // 🚩 Kakao는 application/x-www-form-urlencoded + MultiValueMap 필요
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("grant_type", "authorization_code");
        params.add("client_id", kakaoClientId);
        params.add("redirect_uri", kakaoRedirectUri);
        params.add("code", code);

        // 👇 카카오 앱에서 Client Secret “사용”으로 켜져 있으면 반드시 같이 보내야 함
        if (kakaoClientSecret != null && !kakaoClientSecret.isBlank()) {
            params.add("client_secret", kakaoClientSecret);
        }

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(kakaoTokenUri, request, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            String body = response.getBody();
            throw new RuntimeException("카카오 토큰 요청 실패 (status="
                    + response.getStatusCode() + ", body=" + body + ")");
        }

        JsonNode node = objectMapper.readTree(response.getBody());
        return node.get("access_token").asText();
    }

    // -----------------------------
    // Kakao 사용자 정보 요청
    // -----------------------------
    private KakaoUserInfo getKakaoUserInfo(String accessToken) throws Exception {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                kakaoUserInfoUri,
                HttpMethod.GET,
                request,
                String.class
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            String body = response.getBody();
            throw new RuntimeException("카카오 유저 정보 요청 실패 (status="
                    + response.getStatusCode() + ", body=" + body + ")");
        }

        JsonNode node = objectMapper.readTree(response.getBody());
        JsonNode kakaoAccount = node.get("kakao_account");
        JsonNode profile = kakaoAccount != null ? kakaoAccount.get("profile") : null;

        String email = kakaoAccount != null && kakaoAccount.has("email")
                ? kakaoAccount.get("email").asText()
                : null;

        String nickname = profile != null && profile.has("nickname")
                ? profile.get("nickname").asText()
                : "카카오사용자";

        return new KakaoUserInfo(email, nickname);
    }

    // -----------------------------
    // Naver 토큰 요청
    // -----------------------------
    private String getNaverAccessToken(String code, String state) throws Exception {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("grant_type", "authorization_code");
        params.add("client_id", naverClientId);
        params.add("client_secret", naverClientSecret);
        params.add("code", code);
        params.add("state", state);
        params.add("redirect_uri", naverRedirectUri);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(naverTokenUri, request, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            String body = response.getBody();
            throw new RuntimeException("네이버 토큰 요청 실패 (status="
                    + response.getStatusCode() + ", body=" + body + ")");
        }

        JsonNode node = objectMapper.readTree(response.getBody());
        return node.get("access_token").asText();
    }

    // -----------------------------
    // Naver 사용자 정보 요청
    // -----------------------------
    private NaverUserInfo getNaverUserInfo(String accessToken) throws Exception {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                naverUserInfoUri,
                HttpMethod.GET,
                request,
                String.class
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            String body = response.getBody();
            throw new RuntimeException("네이버 유저 정보 요청 실패 (status="
                    + response.getStatusCode() + ", body=" + body + ")");
        }

        JsonNode node = objectMapper.readTree(response.getBody());
        JsonNode resp = node.get("response");

        String email = resp != null && resp.has("email")
                ? resp.get("email").asText()
                : null;

        String nickname = resp != null && resp.has("nickname")
                ? resp.get("nickname").asText()
                : "네이버사용자";

        return new NaverUserInfo(email, nickname);
    }

    // -----------------------------
    // DB upsert (있으면 로그인, 없으면 가입)
    // -----------------------------
    private UserEntity upsertSocialUser(String email, String nickname, String provider) {

        Optional<UserEntity> optionalUser = userRepository.findByEmail(email);

        UserEntity user = optionalUser.orElseGet(() ->
                UserEntity.builder()
                        .email(email)
                        .password("")     // 소셜 로그인은 비밀번호 사용 안 함
                        .nickname(nickname)
                        .provider(provider)
                        .status("ACTIVE")
                        .role("ROLE_USER")
                        .build()
        );

        user.updateLastLoginAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    // -----------------------------
    // 내부용 record DTO
    // -----------------------------
    private record KakaoUserInfo(String email, String nickname) {}
    private record NaverUserInfo(String email, String nickname) {}
}