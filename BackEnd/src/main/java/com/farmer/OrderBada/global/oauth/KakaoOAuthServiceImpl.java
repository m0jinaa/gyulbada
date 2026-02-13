package com.farmer.OrderBada.global.oauth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

/**
 * 카카오 인가코드 → 액세스 토큰 교환 & 사용자 정보 조회
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KakaoOAuthServiceImpl implements KakaoOAuthService {

    private final RestTemplate restTemplate;

    @Value("${kakao.client-id}")
    private String clientId;
    @Value("${kakao.client-secret:}")
    private String clientSecret;
    @Value("${kakao.redirect-uri}")
    private String redirectUri;

    private static final String TOKEN_URL = "https://kauth.kakao.com/oauth/token";
    private static final String USER_INFO_URL = "https://kapi.kakao.com/v2/user/me";

    public KakaoTokenResponse exchangeCodeForToken(String code) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "authorization_code");
        body.add("client_id", clientId);
        if (clientSecret != null && !clientSecret.isBlank()) {
            body.add("client_secret", clientSecret);
        }
        body.add("redirect_uri", redirectUri);
        body.add("code", code);

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);
        return restTemplate.postForObject(TOKEN_URL, entity, KakaoTokenResponse.class);
    }

    public KakaoUserInfo getUserInfo(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        KakaoUserResponse response = restTemplate.exchange(
                USER_INFO_URL,
                HttpMethod.GET,
                entity,
                KakaoUserResponse.class).getBody();

        if (response == null)
            throw new RuntimeException("카카오 사용자 정보를 가져오지 못했습니다.");

        String nickname = null;
        if (response.getProperties() != null) {
            nickname = response.getProperties().getNickname();
        }

        return new KakaoUserInfo(String.valueOf(response.getId()), nickname);
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class KakaoTokenResponse {
        @JsonProperty("access_token")
        private String accessToken;
        @JsonProperty("refresh_token")
        private String refreshToken;
        @JsonProperty("expires_in")
        private Long expiresIn;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class KakaoUserResponse {
        private Long id;
        private Properties properties;

        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Properties {
            private String nickname;
        }
    }

    public record KakaoUserInfo(String id, String nickname) {
    }
}
