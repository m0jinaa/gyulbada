package com.farmer.OrderBada.domain.user.service;

import org.springframework.stereotype.Service;

import com.farmer.OrderBada.domain.user.model.entity.User;

@Service
public interface UserService {
    boolean deleteUser(long userId);

    User getLoginedUser();

}
