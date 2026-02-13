package com.farmer.OrderBada.global.oauth;

import org.springframework.stereotype.Service;

import com.farmer.OrderBada.global.oauth.KakaoOAuthServiceImpl.KakaoTokenResponse;
import com.farmer.OrderBada.global.oauth.KakaoOAuthServiceImpl.KakaoUserInfo;

@Service
public interface KakaoOAuthService {
    KakaoTokenResponse exchangeCodeForToken(String code);

    KakaoUserInfo getUserInfo(String accessToken);
}
