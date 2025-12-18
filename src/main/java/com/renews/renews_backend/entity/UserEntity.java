package com.renews.renews_backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users") // MySQL users 테이블과 매핑
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // PK

    @Column(nullable = false, unique = true, length = 100)
    private String email; // 로그인 이메일

    @Column(nullable = false, length = 255)
    private String password; // 암호화된 비밀번호(BCrypt 사용 예정)

    @Column(nullable = false, length = 50)
    private String nickname; // 닉네임

    @Column(name = "profile_image_url", length = 255)
    private String profileImageUrl; // 프로필 이미지 (옵션)

    @Column(nullable = false, length = 20)
    private String role; // ROLE_USER / ROLE_ADMIN

    @Column(nullable = false, length = 20)
    private String provider; // LOCAL / KAKAO / NAVER

    @Column(nullable = false, length = 20)
    private String status; // ACTIVE / INACTIVE 등

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt; // 마지막 로그인 시간

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt; // 생성 시간

    @Column(name = "updated_at")
    private LocalDateTime updatedAt; // 수정 시간

    // 엔티티가 처음 저장될 때 자동 세팅
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;

        if (this.status == null) {
            this.status = "ACTIVE"; // 기본 상태
        }
        if (this.role == null) {
            this.role = "ROLE_USER"; // 기본 권한
        }
        if (this.provider == null) {
            this.provider = "LOCAL"; // 기본 가입 타입
        }
    }

    // 엔티티가 수정될 때 자동 세팅
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // 닉네임 변경 등 편의 메서드 (필요시 사용)
    public void updateNickname(String nickname) {
        this.nickname = nickname;
    }

    public void updateProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public void updateLastLoginAt(LocalDateTime time) {
        this.lastLoginAt = time;
    }
}