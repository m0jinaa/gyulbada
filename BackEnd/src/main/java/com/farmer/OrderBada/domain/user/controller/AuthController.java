package com.farmer.OrderBada.domain.user.controller;

import com.farmer.OrderBada.domain.user.model.dto.UserDto;
import com.farmer.OrderBada.domain.user.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 카카오 인가코드 기반 로그인 엔드포인트
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "카카오 로그인 (인가 코드)")
@Slf4j
public class AuthController {

    @Autowired
    private AuthService authService;

    @GetMapping("/kakao")
    @Operation(summary = "카카오 로그인", description = "프론트에서 받은 인가코드로 카카오 토큰/유저 조회 후 JWT 발급")
    public ResponseEntity<?> login(@Valid @RequestParam("code") String code) {
        UserDto response = authService.loginWithKakaoCode(code);

        log.info("카카오 로그인 성공: {}", response);
        return ResponseEntity.ok(response);
    }

    @Data
    public static class KakaoCodeRequest {
        @NotBlank(message = "인가코드는 필수입니다.")
        private String code;
    }
}
