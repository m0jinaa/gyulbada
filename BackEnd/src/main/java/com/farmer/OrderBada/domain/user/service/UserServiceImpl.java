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
    public boolean deleteUser() {
        User user = getLoginedUser();

        if (user != null) {
            log.info("유저 삭제 진행 userId : {}", user.getUserId());

            userRepository.delete(user);
            log.info("유저 삭제 완료");
            return true;
        } else {
            return false;
        }

    }

    public User getLoginedUser() {
        log.info("<<로그인한 유저정보 가져오기>>");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated())
            return null;
        long userId = (long) authentication.getPrincipal();

        User user = userRepository.findByUserId(userId);

        if (user != null)
            log.info("로그인한 유저 userId:{}, name:{}", user.getUserId(), user.getName());
        else {
            log.info("탈퇴한 유저 조회됨 userId: {}", userId);
        }

        return user;
    }
}
