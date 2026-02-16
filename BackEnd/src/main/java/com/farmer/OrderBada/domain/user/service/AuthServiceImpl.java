package com.farmer.OrderBada.domain.user.service;

import com.farmer.OrderBada.domain.user.model.entity.User;
import com.farmer.OrderBada.domain.user.model.repository.UserRepository;
import com.farmer.OrderBada.global.jwt.JwtTokenProvider;
import com.farmer.OrderBada.global.oauth.KakaoOAuthService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.farmer.OrderBada.domain.user.model.dto.UserDto;

/**
 * 카카오 인가코드 → 카카오 토큰/유저 → 우리 JWT 발급 → 사용자/토큰 응답
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_ROLE = "USER";

    @Autowired
    private KakaoOAuthService kakaoOAuthService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Transactional
    public UserDto loginWithKakaoCode(String code) {
        // 1) 인가 코드로 카카오 access token 교환
        var tokenResponse = kakaoOAuthService.exchangeCodeForToken(code);
        if (tokenResponse == null || tokenResponse.getAccessToken() == null) {
            throw new RuntimeException("카카오 토큰 발급에 실패했습니다.");
        }

        // 2) 카카오 사용자 정보 조회
        var kakaoUser = kakaoOAuthService.getUserInfo(tokenResponse.getAccessToken());

        String oauthId = "kakao_".concat(kakaoUser.id());
        // 3) 가입 or 조회
        User user = userRepository.findByIdOAuth2(oauthId)
                .orElseGet(() -> userRepository.save(User.builder()
                        .idOAuth2(oauthId)
                        .name(kakaoUser.nickname() != null ? kakaoUser.nickname() : oauthId)
                        .role(DEFAULT_ROLE)
                        .build()));

        // 4) 우리 JWT 발급
        String accessToken = jwtTokenProvider.createAccessToken(user.getUserId(), user.getRole());
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getUserId());

        return UserDto.builder()
                .userId(user.getIdOAuth2())
                .name(user.getName())
                .role(user.getRole())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

}
