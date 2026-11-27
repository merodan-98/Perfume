package com.perfume.perfume_api.config;

import com.perfume.perfume_api.security.CustomAccessDeniedHandler;
import com.perfume.perfume_api.security.CustomAuthenticationEntryPoint;
import com.perfume.perfume_api.security.FirebaseAuthenticationFilter;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final FirebaseAuthenticationFilter
            firebaseAuthenticationFilter;

    private final CustomAuthenticationEntryPoint
            customAuthenticationEntryPoint;

    private final CustomAccessDeniedHandler
            customAccessDeniedHandler;

    public SecurityConfig(
            FirebaseAuthenticationFilter firebaseAuthenticationFilter,
            CustomAuthenticationEntryPoint customAuthenticationEntryPoint,
            CustomAccessDeniedHandler customAccessDeniedHandler
    ) {

        this.firebaseAuthenticationFilter =
                firebaseAuthenticationFilter;

        this.customAuthenticationEntryPoint =
                customAuthenticationEntryPoint;

        this.customAccessDeniedHandler =
                customAccessDeniedHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

                // CSRF 비활성화
                .csrf(csrf -> csrf.disable())

                // 세션을 사용하지 않는 인증 방식
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // 인증 및 접근 권한 설정
                .authorizeHttpRequests(auth -> auth

                        // Swagger / OpenAPI 접근 허용
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // API 요청은 Firebase 인증 필수
                        .requestMatchers("/api/**")
                        .authenticated()

                        .anyRequest().permitAll()
                )

                // 인증 및 접근 권한 오류 처리
                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                customAuthenticationEntryPoint
                        )

                        .accessDeniedHandler(
                                customAccessDeniedHandler
                        )
                )

                // 기본 로그인 방식 비활성화
                .formLogin(form -> form.disable())

                .httpBasic(httpBasic -> httpBasic.disable())

                // Firebase 인증 필터 등록
                .addFilterBefore(
                        firebaseAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // Firebase 필터의 서블릿 컨테이너 자동 등록 방지
    @Bean
    public FilterRegistrationBean<FirebaseAuthenticationFilter>
    firebaseFilterRegistration(
            FirebaseAuthenticationFilter filter
    ) {

        FilterRegistrationBean<FirebaseAuthenticationFilter>
                registration = new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
}