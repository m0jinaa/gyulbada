package com.farmer.OrderBada.domain.contact.model.dto;

import com.farmer.OrderBada.domain.contact.model.entity.Contact;
import lombok.*;

@Builder
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ContactDto {
    long contactId;

    String nickname;

    String name;

    String phoneNumber1;

    String phoneNumber2;

    String address;

    String addressDetail;

    String entranceInstruction;

    public static ContactDto toDto(Contact contact) {
        return ContactDto.builder()
                .contactId(contact.getContactId())
                .nickname(contact.getNickname())
                .name(contact.getName())
                .phoneNumber1(contact.getPhoneNumber1())
                .phoneNumber2(contact.getPhoneNumber2())
                .address(contact.getAddress())
                .addressDetail(contact.getAddressDetail())
                .entranceInstruction(contact.getEntranceInstruction())
                .build();
    }

}
