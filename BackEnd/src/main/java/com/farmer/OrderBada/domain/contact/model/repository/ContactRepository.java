package com.farmer.OrderBada.domain.contact.model.repository;

import com.farmer.OrderBada.domain.contact.model.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    boolean existsContactByUser_UserIdAndNickname(Long userId, String nickname);
}
