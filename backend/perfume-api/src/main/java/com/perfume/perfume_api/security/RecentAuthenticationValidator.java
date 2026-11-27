package com.perfume.perfume_api.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;

@Component
public class RecentAuthenticationValidator {

    private static final Duration MAX_AUTH_AGE =
            Duration.ofMinutes(5);

    public void validate(Authentication authentication) {

        // 인증 여부 확인
        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "인증이 필요합니다."
            );
        }

        // Firebase 인증 정보 확인
        if (!(authentication.getDetails()
                instanceof FirebaseAuthenticationDetails details)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "최근 인증 정보를 확인할 수 없습니다. 다시 로그인해 주세요."
            );
        }

        Instant authTime = details.authTime();
        Instant now = Instant.now();

        // 인증 시간 유효성 확인
        if (authTime == null || authTime.isAfter(now)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "인증 시간이 올바르지 않습니다. 다시 로그인해 주세요."
            );
        }

        // 마지막 인증 이후 경과 시간 계산
        Duration authAge = Duration.between(
                authTime,
                now
        );

        // 최근 인증 여부 확인
        if (authAge.compareTo(MAX_AUTH_AGE) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "보안을 위해 다시 로그인한 후 진행해 주세요."
            );
        }
    }
}