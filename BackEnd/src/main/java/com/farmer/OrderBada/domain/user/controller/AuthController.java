package com.farmer.OrderBada.domain.user.controller;

import com.farmer.OrderBada.domain.user.model.dto.UserDto;
import com.farmer.OrderBada.domain.user.service.AuthService;
import com.farmer.OrderBada.global.jwt.JwtTokenProvider;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.security.AuthProvider;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 카카오 인가코드 기반 로그인 엔드포인트
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "카카오 회원가입 및 토큰 API")
@Slf4j
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @GetMapping("/kakao")
    @Operation(summary = "카카오 로그인", description = "프론트에서 받은 인가코드로 카카오 토큰/유저 조회 후 JWT 발급")
    public ResponseEntity<?> login(@Valid @RequestParam("code") String code) {
        UserDto response = authService.loginWithKakaoCode(code);

        log.info("카카오 로그인 성공: {}", response);

        ResponseCookie cookie = ResponseCookie.from("refreshToken", response.getRefreshToken())
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(7 * 24 * 60 * 60)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(Map.of("user", response));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @CookieValue("refreshToken") String refreshToken) {

        if (!jwtTokenProvider.validateRefreshToken(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Long userId = jwtTokenProvider.getUserId(refreshToken);

        String newAccessToken = jwtTokenProvider.createAccessToken(userId, "USER");
        String newRefreshToken = jwtTokenProvider.createRefreshToken(userId);

        ResponseCookie cookie = ResponseCookie.from("refreshToken", newRefreshToken)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(7 * 24 * 60 * 60)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(Map.of("accessToken", newAccessToken));

    }

    @Data
    public static class KakaoCodeRequest {
        @NotBlank(message = "인가코드는 필수입니다.")
        private String code;
    }
}
