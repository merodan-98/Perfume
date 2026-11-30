package com.perfume.perfume_api.security;

import com.google.firebase.auth.FirebaseToken;

import com.perfume.perfume_api.common.ApiResponse;
import com.perfume.perfume_api.user.deletion.repository.AccountDeletionJobRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class FirebaseAuthenticationFilter
        extends OncePerRequestFilter {

    private final FirebaseAuthService firebaseAuthService;

    private final AccountDeletionJobRepository
            accountDeletionJobRepository;

    private final JsonMapper jsonMapper;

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

        FirebaseToken decodedToken;
        Instant authTime = null;

        try {

            // Firebase 토큰 검증
            decodedToken =
                    firebaseAuthService.verifyToken(idToken);

            // Firebase 실제 인증 시간 추출
            Object authTimeClaim =
                    decodedToken.getClaims().get("auth_time");

            if (authTimeClaim instanceof Number number) {

                authTime = Instant.ofEpochSecond(
                        number.longValue()
                );
            }

        } catch (RuntimeException e) {

            SecurityContextHolder.clearContext();

            filterChain.doFilter(request, response);
            return;
        }

        String firebaseUid = decodedToken.getUid();

        // 회원 탈퇴 API를 제외한 일반 API 접근 제한
        if (!isAccountDeletionRequest(request)) {

            boolean deletionRequested;

            try {

                deletionRequested =
                        accountDeletionJobRepository
                                .existsByFirebaseUid(firebaseUid);

            } catch (RuntimeException e) {

                SecurityContextHolder.clearContext();

                log.error(
                        "회원 탈퇴 상태 조회 실패",
                        e
                );

                writeErrorResponse(
                        response,
                        HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "현재 사용자 상태를 확인할 수 없습니다."
                );

                return;
            }

            if (deletionRequested) {

                SecurityContextHolder.clearContext();

                writeErrorResponse(
                        response,
                        HttpServletResponse.SC_FORBIDDEN,
                        "회원 탈퇴가 진행 중이거나 완료된 계정입니다."
                );

                return;
            }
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

        filterChain.doFilter(request, response);
    }

    // 회원 탈퇴 API 요청인지 확인
    private boolean isAccountDeletionRequest(
            HttpServletRequest request
    ) {

        return "DELETE".equals(request.getMethod()) &&
                "/api/users/me".equals(request.getServletPath());
    }

    // 공통 JSON 오류 응답
    private void writeErrorResponse(
            HttpServletResponse response,
            int status,
            String message
    ) throws IOException {

        response.setStatus(status);

        response.setContentType(
                MediaType.APPLICATION_JSON_VALUE
        );

        response.setCharacterEncoding(
                StandardCharsets.UTF_8.name()
        );

        response.getWriter().write(
                jsonMapper.writeValueAsString(
                        ApiResponse.fail(message)
                )
        );
    }
}