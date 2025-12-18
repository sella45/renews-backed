package com.renews.renews_backend.repository;

import com.renews.renews_backend.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    // 이메일로 사용자 조회 (로그인 시 사용)
    Optional<UserEntity> findByEmail(String email);

    // 이메일 중복 체크
    boolean existsByEmail(String email);

    // 닉네임 중복 체크(필요 시)
    boolean existsByNickname(String nickname);
}