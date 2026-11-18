package com.farmer.OrderBada.domain.jumun.controller;

import com.farmer.OrderBada.domain.jumun.model.dto.DeliveryInfoModifyDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunListResponseDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunRequestDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunResponseDto;
import com.farmer.OrderBada.domain.jumun.service.JumunService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@Tag(name = "주문 관련 사용자 API", description = "OrderBada의 주문 관련 사용자용 REST API 명세를 제공")
@RequestMapping("/jumun")
public class BuyerJumunController {
    private static final String SUCCESS = "success";
    private static final String FAIL = "fail";

    @Autowired
    private JumunService jumunService;

    @GetMapping
    @Operation(summary = "주문 리스트 조회하기", description = "로그인한 유저의 주문리스트 조회")
    public ResponseEntity<?> getJumunList() {
        log.info("주문 리스트 조회 시도");

        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status = HttpStatus.OK;

        try {
            List<JumunListResponseDto> jumunListResponseDto = jumunService.getJumunList();

            resultMap.put("message", SUCCESS);
            resultMap.put("jumunList", jumunListResponseDto);
            status = HttpStatus.OK;
        } catch (IllegalStateException e) {
            // 주문은 존재하나, 상세가 없는 주문이 존재
            resultMap.put("message", e.getMessage());
            status = HttpStatus.CONFLICT;
        } catch (Exception e) {
            log.error("주문 리스트 조회 중 서버 오류", e);
            resultMap.put("message", "주문 리스트 조회 중 오류가 발생했습니다.");
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return new ResponseEntity<>(resultMap, status);
    }

    @GetMapping("/{jumunId}")
    @Operation(summary = "주문 단일 조회하기", description = "jumunId로 주문정보 조회")
    public ResponseEntity<?> getJumun(@PathVariable Long jumunId) {
        log.info("단일 주문 조회 시도 : jumunId={}", jumunId);

        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status = HttpStatus.OK;

        try {
            JumunResponseDto jumunResponseDto = jumunService.getJumun(jumunId);

            resultMap.put("message", SUCCESS);
            resultMap.put("jumun", jumunResponseDto);
            status = HttpStatus.OK;
        } catch (IllegalArgumentException e) {
            // 주문 존재하지 않음
            resultMap.put("message", e.getMessage());
            status = HttpStatus.NOT_FOUND;
        } catch (SecurityException e) {
            // 다른 사용자 주문 조회
            resultMap.put("message", e.getMessage());
            status = HttpStatus.FORBIDDEN;
        } catch (IllegalStateException e) {
            // 주문은 존재하나, 상세가 없음
            resultMap.put("message", e.getMessage());
            status = HttpStatus.CONFLICT;
        } catch (Exception e) {
            log.error("주문 조회 중 서버 오류 : jumunId={}", jumunId, e);
            resultMap.put("message", "주문 조회 중 오류가 발생했습니다.");
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return new ResponseEntity<>(resultMap, status);
    }

    @PostMapping
    @Operation(summary = "주문 등록하기", description = "상품정보 및 주소정보 받아서 주문 등록하기")
    public ResponseEntity<?> createJumun(@RequestBody JumunRequestDto jumunRequestDto) {
        log.info("주문 등록 시도 : jumunRequestDto={}", jumunRequestDto);

        Map<String, Object> resultMap = new HashMap<>();

        try {
            Long jumunId = jumunService.createJumun(jumunRequestDto);

            log.info("주문 등록 성공");
            resultMap.put("message", SUCCESS);
            resultMap.put("jumunId", jumunId);
            return new ResponseEntity<>(resultMap, HttpStatus.CREATED);

        } catch (IllegalArgumentException e) {

            log.warn("주문 요청값 오류 : {}", e.getMessage());

            resultMap.put("message", e.getMessage());

            return new ResponseEntity<>(
                    resultMap,
                    HttpStatus.BAD_REQUEST);

        } catch (IllegalStateException e) {

            log.warn("주문 불가 상태 : {}", e.getMessage());

            resultMap.put("message", e.getMessage());

            return new ResponseEntity<>(
                    resultMap,
                    HttpStatus.CONFLICT);

        } catch (Exception e) {

            log.error("주문 등록 중 서버 오류", e);

            resultMap.put("message", "주문 등록 중 오류가 발생했습니다.");

            return new ResponseEntity<>(
                    resultMap,
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 주문 취소
    @PostMapping("/{jumunId}/cancel")
    @Operation(summary = "주문 취소", description = "구매자가 입금 전에 주문 취소")
    public ResponseEntity<?> updateJumunPaymentState(@PathVariable Long jumunId) {
        log.info("주문 취소 : {}", jumunId);

        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status;

        try {
            jumunService.cancelJumun(jumunId);

            resultMap.put("message", SUCCESS);
            status = HttpStatus.OK;

        } catch (IllegalArgumentException e) {
            // 잘못된 주문번호
            resultMap.put("message", e.getMessage());
            status = HttpStatus.NOT_FOUND;

        } catch (AccessDeniedException e) {
            // 로그인 유저와 주문자가 일치하지 않음
            resultMap.put("message", e.getMessage());
            status = HttpStatus.FORBIDDEN;

        } catch (IllegalStateException e) {
            // 주문은 존재하나, 상세가 없음
            resultMap.put("message", e.getMessage());
            status = HttpStatus.CONFLICT;
        } catch (ResponseStatusException e) {
            // 없는 주문, 취소된 주문, 이미 처리 완료된 주문
            resultMap.put("message", e.getReason());
            status = HttpStatus.valueOf(e.getStatusCode().value());

        } catch (Exception e) {
            log.error("입금 확인 처리 중 서버 오류", e);
            resultMap.put("message", "입금 확인 처리 중 오류가 발생했습니다.");
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return new ResponseEntity<>(resultMap, status);
    }

    @PatchMapping("/{jumunDetailId}/delivery")
    @Operation(summary = "배송 정보 수정", description = "구매자가 배송 정보 수정")
    public ResponseEntity<?> modifyDeliveryInfo(@PathVariable Long jumunDetailId,
            @RequestBody DeliveryInfoModifyDto deliveryInfoModifyDto) {
        log.info("배송 정보 수정 : {}", jumunDetailId);

        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status;

        try {
            jumunService.modifyDeliveryInfo(jumunDetailId, deliveryInfoModifyDto);

            resultMap.put("message", SUCCESS);
            status = HttpStatus.OK;

        } catch (AccessDeniedException e) {
            // 로그인 유저와 주문자가 일치하지 않음
            resultMap.put("message", e.getMessage());
            status = HttpStatus.FORBIDDEN;

        } catch (ResponseStatusException e) {
            // 주문상세 x, 배송 정보를 수정 할 수 없는 상태(preparing, delivering 등 waiting이 아닌 상태)인 주문상세
            resultMap.put("message", e.getReason());
            status = HttpStatus.valueOf(e.getStatusCode().value());

        } catch (Exception e) {
            log.error("배송 정보 수정 중 서버 오류", e);
            resultMap.put("message", "배송 정보 수정 중 오류가 발생했습니다.");
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return new ResponseEntity<>(resultMap, status);
    }
}
