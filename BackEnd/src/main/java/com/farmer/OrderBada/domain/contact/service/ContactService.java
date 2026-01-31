package com.farmer.OrderBada.domain.contact.service;

import com.farmer.OrderBada.domain.contact.model.dto.ContactDto;
import com.farmer.OrderBada.domain.contact.model.entity.Contact;

import java.sql.SQLException;

public interface ContactService {
    boolean addContact(ContactDto contactDto) throws SQLException;
}
