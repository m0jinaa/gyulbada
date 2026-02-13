package com.farmer.OrderBada.domain.user.service;

import org.springframework.stereotype.Service;

import com.farmer.OrderBada.domain.user.model.dto.UserDto;

@Service
public interface AuthService {

    UserDto loginWithKakaoCode(String code);

}
