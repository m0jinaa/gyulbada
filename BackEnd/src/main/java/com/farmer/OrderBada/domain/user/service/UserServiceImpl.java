package com.farmer.OrderBada.domain.user.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.farmer.OrderBada.domain.user.model.entity.User;
import com.farmer.OrderBada.domain.user.model.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public boolean deleteUser(long userId) {
        return userRepository.deleteByUserId(userId) == 1;
    }

    public User getLoginedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated())
            return null;
        long userId = (long) authentication.getPrincipal();

        User user = userRepository.findByUserId(userId);

        return user;
    }
}
