package com.farmer.OrderBada.domain.user.model.repository;

import com.farmer.OrderBada.domain.user.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * User 엔티티 Repository
 *
 * - 카카오 고유 ID(idOAuth2)로 사용자 조회/존재여부 확인
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    User findByUserId(long userId);

    Optional<User> findByIdOAuth2(String idOAuth2);

    boolean existsByIdOAuth2(String idOAuth2);

    int deleteByUserId(long userId);
}
