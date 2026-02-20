package com.farmer.OrderBada.domain.contact.service;

import com.farmer.OrderBada.domain.contact.model.dto.ContactDto;

import java.sql.SQLException;

public interface ContactService {
    boolean addContact(ContactDto contactDto) throws SQLException;
}
