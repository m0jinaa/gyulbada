package com.farmer.OrderBada.domain.jumun.controller;

import com.farmer.OrderBada.domain.jumun.model.dto.ExcelDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunPaymentResponseDto;
import com.farmer.OrderBada.domain.jumun.model.dto.MailDto;
import com.farmer.OrderBada.domain.jumun.model.dto.ShippingInfoRequestDto;
import com.farmer.OrderBada.domain.jumun.model.enums.PaymentState;
import com.farmer.OrderBada.domain.jumun.service.ExcelService;
import com.farmer.OrderBada.domain.jumun.service.JumunService;
import com.farmer.OrderBada.domain.jumun.service.MailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@Tag(name = "주문 관련 판매자 API", description = "OrderBada의 주문 관련 판매자용 REST API 명세를 제공")
@RequestMapping("/owner/jumun")
public class OwnerJumunController {
    private static final String SUCCESS = "success";
    private static final String FAIL = "fail";
    @Autowired
    private JumunService jumunService;
    @Autowired
    private ExcelService excelService;
    @Autowired
    private MailService mailService;

    @Value("${example.emailReceiver}")
    private String emailReceiver;

    @Value("${example.emailName}")
    private String emailName;

    @Value("${example.emailContent}")
    private String emailContent;

    // 주문 관련 API

    // 결제 상태 조회
    // paymentState가 없으면 모든 결제 상태 조회
    // paymentState가 있으면 해당 결제 상태 조회
    @GetMapping("/payment")
    @Operation(summary = "결제 상태별 주문 조회", description = "전체 주문 또는 결제 상태별 주문 목록을 조회")
    public ResponseEntity<?> getJumunPaymentList(@RequestParam(required = false) PaymentState paymentState) {
        log.info("결제 상태 조회 : {}", paymentState);

        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status;

        try {
            List<JumunPaymentResponseDto> jumunPaymentResponseDtoList = jumunService.getJumunPaymentList(paymentState);

            resultMap.put("message", SUCCESS);
            resultMap.put("jumunPaymentList", jumunPaymentResponseDtoList);
            status = HttpStatus.OK;

        } catch (SecurityException e) {
            // 판매자가 아닌 사용자의 접근
            resultMap.put("message", e.getMessage());
            status = HttpStatus.FORBIDDEN;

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

    @GetMapping
    @Operation(tags = "")
    public ResponseEntity<?> getJumunList() {
        log.info("주문 목록 가져오기");

        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status;

        try {
            status = HttpStatus.OK;
        } catch (Exception e) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return new ResponseEntity<>(resultMap, status);
    }

    // 배송 관련 API

    @PostMapping("/email")
    @Operation(tags = "택배사로 메일 전송", description = "선택한 주문 목록을 엑셀로 만들어 택배사 이메일로 전송합니다.")
    public ResponseEntity<?> sendEmail(@RequestBody List<Long> idList) {
        log.info("이메일로 보내고 싶은 주문 id : {}", idList);
        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status;
        boolean sent;
        try {
            List<ExcelDto> list = jumunService.getJumunListForEmail(idList);

            Workbook wb = excelService.makeIntoExcel(list);

            MailDto mailDto = MailDto.builder()
                    .content(emailContent)
                    .to(emailReceiver)
                    .fromName(emailName)
                    .wb(wb)
                    .build();

            sent = mailService.sendMail(mailDto);

            if (sent) {
                log.info("이메일 전송 결과 : {}", "성공");
                resultMap.put("message", SUCCESS);
                status = HttpStatus.OK;
            } else {
                log.info("이메일 전송 결과 : {}", "실패");
                resultMap.put("message", FAIL);
                status = HttpStatus.ACCEPTED;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("이메일 전송 실패 : {}", e);
            resultMap.put("message", e.getMessage());
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return new ResponseEntity<>(resultMap, status);
    }

    @PostMapping("/{jumunDetailId}")
    @Operation(summary = "운송장 번호 등록", description = "운송장 목록 받아서 주문 상세에 등록")
    public ResponseEntity<?> setTrackingNumber(@PathVariable Long jumunDetailId,
            @RequestBody List<ShippingInfoRequestDto> trackingNumberList) {
        log.info("운송장 번호 등록 시도 : jumunDetailId={}, trackingNumberList={}", jumunDetailId, trackingNumberList);

        Map<String, Object> resultMap = new HashMap<>();
        HttpStatus status = HttpStatus.OK;

        int ret;

        try {
            ret = jumunService.setTrackingNumber(jumunDetailId, trackingNumberList);

            if (ret == 1) {
                log.info("운송장 번호 등록 성공");
                resultMap.put("message", SUCCESS);
                status = HttpStatus.OK;
            } else if (ret == 0) {
                log.error("주문상세번호 존재하지 않음");
                resultMap.put("message", "주문상세번호 존재하지 않음");
                status = HttpStatus.BAD_REQUEST;
            } else if (ret == -1) {
                log.error("주문수량보다 초과");
                resultMap.put("message", "주문수량보다 초과");
                status = HttpStatus.BAD_REQUEST;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("운송장 번호 등록 실패 : {}", e);
            resultMap.put("message", e.getMessage());
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return new ResponseEntity<>(resultMap, status);
    }

}
