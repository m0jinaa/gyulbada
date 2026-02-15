package com.farmer.OrderBada.domain.user.service;

import org.springframework.stereotype.Service;

@Service
public interface UserService {
    boolean deleteUser(long userId);

}
