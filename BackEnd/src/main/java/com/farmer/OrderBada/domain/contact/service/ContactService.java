package com.farmer.OrderBada.domain.contact.service;

import com.farmer.OrderBada.domain.contact.model.dto.ContactDto;

import java.sql.SQLException;
import java.util.List;

public interface ContactService {
    boolean addContact(ContactDto contactDto) throws SQLException;

    List<ContactDto> getContacts() throws SQLException;

    boolean modifyContact(ContactDto contactDto) throws SQLException;

    boolean deleteContact(long contactId) throws SQLException;
}
