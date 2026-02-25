package com.farmer.OrderBada.domain.contact.model.repository;

import com.farmer.OrderBada.domain.contact.model.entity.Contact;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    boolean existsContactByUser_UserIdAndNickname(Long userId, String nickname);

    List<Contact> findByUser_UserId(long userId);

    Contact findByUser_UserIdAndContactId(long userId, long contactId);
}
