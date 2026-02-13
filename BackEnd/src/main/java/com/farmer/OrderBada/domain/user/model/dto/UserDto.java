package com.farmer.OrderBada.domain.user.model.dto;

import lombok.Builder;
import lombok.Setter;
import lombok.ToString;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.farmer.OrderBada.domain.user.model.entity.User;

import lombok.AllArgsConstructor;

@Builder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UserDto {
    String userId;
    String name;
    String role;
    String deviceToken;
    String accessToken;
    String refreshToken;

    public UserDto toDto(User user, String accessToken, String refreshToken) {
        return UserDto.builder()
                .userId(user.getIdOAuth2())
                .name(user.getName())
                .role(user.getRole())
                .deviceToken(user.getDeviceToken())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }
}
