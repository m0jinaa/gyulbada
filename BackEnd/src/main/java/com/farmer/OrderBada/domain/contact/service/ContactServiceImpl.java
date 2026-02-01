package com.farmer.OrderBada.domain.contact.service;

import com.farmer.OrderBada.domain.contact.model.dto.ContactDto;
import com.farmer.OrderBada.domain.contact.model.entity.Contact;
import com.farmer.OrderBada.domain.contact.model.repository.ContactRepository;
import com.farmer.OrderBada.domain.user.model.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLException;

@Slf4j
@Service
public class ContactServiceImpl implements ContactService {
    @Autowired
    ContactRepository contactRepository;

    @Override
    public boolean addContact(ContactDto contactDto) throws SQLException {
        // TODO: userService에 로그인한 유저 정보 알아오는 function 만들기
        // User user = userService.getLoginUser();
        // 현재는 임시로 하드코딩된 userId 사용 (실제 구현 시 제거 필요)
        User user = User.builder()
                .userId(1L)
                .build();

        // 동일한 유저가 같은 닉네임을 가진 연락처를 가지고 있다면 false return
        if (contactRepository.existsContactByUser_UserIdAndNickname(user.getUserId(), contactDto.getNickname())) {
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
                .build();

        contactRepository.save(contact);

        return true;
    }
}
