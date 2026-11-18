package com.farmer.OrderBada.domain.contact.service;

import com.farmer.OrderBada.domain.contact.model.dto.ContactDto;
import com.farmer.OrderBada.domain.contact.model.entity.Contact;
import com.farmer.OrderBada.domain.contact.model.repository.ContactRepository;
import com.farmer.OrderBada.domain.user.model.entity.User;
import com.farmer.OrderBada.domain.user.service.UserService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ContactServiceImpl implements ContactService {

    @Autowired
    ContactRepository contactRepository;

    @Autowired
    UserService userService;

    @Override
    @Transactional
    public boolean addContact(ContactDto contactDto) throws SQLException {

        User user = userService.getLoginedUser();

        // 동일한 유저가 같은 닉네임을 가진 연락처를 가지고 있다면 false return
        if (user == null || contactRepository.existsContactByUser_UserIdAndNickname(user.getUserId(),
                contactDto.getNickname())) {
            return false;
        }

        Contact contact = Contact.builder()
                .user(user)
                .nickname(contactDto.getNickname())
                .name(contactDto.getName())
                .phoneNumber1(contactDto.getPhoneNumber1())
                .phoneNumber2(contactDto.getPhoneNumber2())
                .address(contactDto.getAddress())
                .addressDetail(contactDto.getAddressDetail())
                .entranceInstruction(contactDto.getEntranceInstruction())
                .build();

        contactRepository.save(contact);

        return true;
    }

    @Override
    public List<ContactDto> getContacts() throws SQLException {
        User user = userService.getLoginedUser();
        long userId = user.getUserId();

        log.info("회원번호 {}로 연락처 목록 조회하기", userId);
        List<Contact> contacts = contactRepository.findByUser_UserId(userId);
        List<ContactDto> list = new ArrayList<>();

        log.info("연락처 Entity에서 Dto로 형태 변환");
        contacts.forEach(c -> list.add(ContactDto.toDto(c)));

        return list;

    }

    @Override
    @Transactional
    public boolean modifyContact(ContactDto contactDto) throws SQLException {

        boolean exist;

        User user = userService.getLoginedUser();
        long userId = user.getUserId();

        Contact contact = contactRepository.findByUser_UserIdAndContactId(userId, contactDto.getContactId());

        if (contact == null) {
            log.info("로그인한 userId : {}는 contactId : {} 인 연락처가 없음");
            return false;
        } else {
            log.info("로그인한 userId와 contactId를 가지는 연락처 존재");

            exist = contactRepository.existsContactByUser_UserIdAndNickname(userId, contactDto.getNickname());

            if (exist) {
                log.info("닉네임 : {} 중복으로 수정 불가", contactDto.getNickname());
                return false;
            }

            contact.setNickname(contactDto.getNickname());
            contact.setName(contactDto.getName());
            contact.setPhoneNumber1(contactDto.getPhoneNumber1());
            contact.setPhoneNumber2(contactDto.getPhoneNumber2());
            contact.setAddress(contactDto.getAddress());
            contact.setAddressDetail(contactDto.getAddressDetail());
            contact.setEntranceInstruction(contactDto.getEntranceInstruction());

            return contactRepository.save(contact) != null;
        }

    }

    @Override
    public boolean deleteContact(long contactId) throws SQLException {
        User user = userService.getLoginedUser();

        long userId = user.getUserId();

        Contact contact = contactRepository.findByUser_UserIdAndContactId(userId, contactId);

        if (contact != null) {
            log.info("삭제하고자하는 contactId:{}, userId:{}", contactId, userId);
            contactRepository.delete(contact);
            return true;
        } else {
            return false;
        }

    }
}
