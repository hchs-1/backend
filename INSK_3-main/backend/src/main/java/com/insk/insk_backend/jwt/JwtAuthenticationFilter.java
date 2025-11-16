package com.insk.insk_backend.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        try {
            // ✅ 1️⃣ Authorization 헤더에서 토큰 추출
            String token = jwtTokenProvider.resolveToken(request);

            if (token != null) {
                // ✅ 2️⃣ 토큰 유효성 검증
                if (jwtTokenProvider.validateToken(token)) {
                    // ✅ 3️⃣ 인증 객체 생성 및 SecurityContext에 저장
                    Authentication authentication = jwtTokenProvider.getAuthentication(token);
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    log.debug("✅ JWT 인증 성공 - email: {}", authentication.getName());
                } else {
                    log.warn("❌ JWT 토큰이 유효하지 않습니다: {}", token);
                }
            } else {
                log.trace("헤더에 Authorization 토큰이 없습니다. (URI: {})", request.getRequestURI());
            }

        } catch (Exception e) {
            // ✅ JWT 관련 예외 처리
            log.error("JWT 필터 처리 중 예외 발생: {}", e.getMessage(), e);
            // 인증 오류가 발생했더라도 필터 체인은 계속 진행 (다른 필터가 처리)
        }

        // ✅ 4️⃣ 다음 필터로 요청 전달
        filterChain.doFilter(request, response);
    }
}
