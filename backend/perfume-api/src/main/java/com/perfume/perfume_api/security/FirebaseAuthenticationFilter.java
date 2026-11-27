package com.perfume.perfume_api.security;

import com.google.firebase.auth.FirebaseToken;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

@Component
public class FirebaseAuthenticationFilter
        extends OncePerRequestFilter {

    private final FirebaseAuthService firebaseAuthService;

    public FirebaseAuthenticationFilter(
            FirebaseAuthService firebaseAuthService
    ) {
        this.firebaseAuthService = firebaseAuthService;
    }

    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request
    ) {

        String path = request.getServletPath();

        return !path.startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        // Authorization 헤더 확인
        if (authorizationHeader == null ||
                !authorizationHeader.regionMatches(
                        true, 0, "Bearer ", 0, 7
                )) {

            filterChain.doFilter(request, response);
            return;
        }

        // Firebase ID Token 추출
        String idToken =
                authorizationHeader.substring(7).strip();

        if (idToken.isBlank()) {

            filterChain.doFilter(request, response);
            return;
        }

        try {

            // Firebase 토큰 검증
            FirebaseToken decodedToken =
                    firebaseAuthService.verifyToken(idToken);

            String firebaseUid = decodedToken.getUid();

            // Firebase 실제 인증 시간 추출
            Object authTimeClaim =
                    decodedToken.getClaims().get("auth_time");

            Instant authTime = null;

            if (authTimeClaim instanceof Number number) {

                authTime = Instant.ofEpochSecond(
                        number.longValue()
                );
            }

            // 인증 객체 생성
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            firebaseUid,
                            null,
                            List.of(
                                    new SimpleGrantedAuthority(
                                            "ROLE_USER"
                                    )
                            )
                    );

            // Firebase 추가 인증 정보 저장
            authentication.setDetails(
                    new FirebaseAuthenticationDetails(authTime)
            );

            // 새로운 SecurityContext 생성
            SecurityContext context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);

            SecurityContextHolder.setContext(context);

        } catch (RuntimeException e) {

            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}