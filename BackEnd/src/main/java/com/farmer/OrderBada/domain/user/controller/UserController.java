package com.farmer.OrderBada.domain.user.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.security.core.Authentication;

import com.farmer.OrderBada.domain.user.service.UserService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/user")
@Tag(name = "User", description = "회원 관리 API")
@Slf4j
public class UserController {
    @Autowired
    private UserService userService;

    @DeleteMapping
    public ResponseEntity<?> deleteUser(Authentication authentication) {

        long userId = (long) authentication.getPrincipal();

        // DB에서 userId로 유저 제거
        boolean success = userService.deleteUser(userId);

        // 제거 성공 시 200 return
        if (success) {

            // cookie에서 refreshToken 제거
            ResponseCookie deleteCookie = ResponseCookie.from("refreshToken", "")
                    .httpOnly(true)
                    .secure(true)
                    .path("/")
                    .maxAge(0)
                    .build();

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, deleteCookie.toString())
                    .build();
        } else {
            return ResponseEntity.accepted().build();
        }
    }

}
