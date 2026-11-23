package com.farmer.OrderBada.domain.contact.controller;

import com.farmer.OrderBada.domain.contact.model.dto.ContactDto;
import com.farmer.OrderBada.domain.contact.service.ContactService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Slf4j
@RestController
@Tag(name = "Contact API", description = "Orderbada에서 필요한 연락처 관련 RESTAPI 명세를 제공")
@RequestMapping("/contact")
public class ContactController {
    private static final String SUCCESS = "success";
    private static final String FAIL = "fail";

    @Autowired
    ContactService contactService;

    @GetMapping
    @Operation(summary = "연락처 목록 조회 API", description = "로그인한 유저가 가지고 있는 연락처 목록 조회")
    public ResponseEntity<?> getContacts() {
        log.info("로그인한 유저의 연락처 목록 조회 시작");

        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status;

        try {
            List<ContactDto> list = contactService.getContacts();
            log.info("연락처 목록 조회 성공");
            resultMap.put("contactList", list);
            resultMap.put("message", SUCCESS);
            status = HttpStatus.OK;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("연락처 목록 조회 실패 : {}", e);
            resultMap.put("message", FAIL);
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return new ResponseEntity<>(resultMap, status);

    }

    @PostMapping
    @Operation(summary = "연락처 저장 API", description = "주소록 정보 받아서 로그인 유저의 주소록으로 추가")
    public ResponseEntity<?> addContact(@RequestBody ContactDto contactDto) {
        log.info("저장하려는 연락처 : {}", contactDto);
        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status;

        boolean saved;

        try {
            saved = contactService.addContact(contactDto);

            if (saved) {
                log.info("연락처 저장 성공");
                resultMap.put("message", SUCCESS);
                status = HttpStatus.OK;
            } else {
                log.info("연락처 저장 실패 : 중복 닉네임 존재");
                resultMap.put("message", FAIL);
                status = HttpStatus.ACCEPTED;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("연락처 저장 실패 : {}", e);
            resultMap.put("message", e.getMessage());
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return new ResponseEntity<>(resultMap, status);
    }

    @PutMapping
    @Operation(summary = "연락처 수정 API", description = "contactId와 userId 및 닉네임 중복 조회 후 수정")
    public ResponseEntity<?> modifyContact(@RequestBody ContactDto contactDto) {
        log.info("수정하고자하는 연락처 contactDto:{}", contactDto);
        HttpStatus status;
        Map<String, Object> resultMap = new HashMap<>();

        try {
            if (contactService.modifyContact(contactDto)) {
                status = HttpStatus.OK;
                resultMap.put("message", SUCCESS);
            } else {
                status = HttpStatus.ACCEPTED;
                resultMap.put("message", FAIL);
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error("연락처 수정 실패 ", e);
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            resultMap.put("message", e.getMessage());
        }

        return new ResponseEntity<>(resultMap, status);
    }

    @DeleteMapping("/{contactId}")
    @Operation(summary = "연락처 삭제 API", description = "로그인된 userId와 contactId 검증 후  연락처 삭제")
    public ResponseEntity<?> deleteContact(@PathVariable long contactId) {
        log.info("삭제하고자하는 연락처 contactId: {}", contactId);

        HttpStatus status;
        Map<String, Object> resultMap = new HashMap<>();

        try {
            if (contactService.deleteContact(contactId)) {
                log.info("연락처 삭제 성공 :{}", contactId);
                status = HttpStatus.OK;
                resultMap.put("message", SUCCESS);
            } else {
                log.info("연락처 삭제 실패");
                status = HttpStatus.ACCEPTED;
                resultMap.put("message", FAIL);
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.error("연락처 삭제 중 에러 발생", e);
            resultMap.put("message", e.getMessage());
            status = HttpStatus.INTERNAL_SERVER_ERROR;

        }

        return new ResponseEntity<>(resultMap, status);
    }
}
