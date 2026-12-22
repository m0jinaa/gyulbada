package com.farmer.OrderBada.domain.jumun.service;

import com.farmer.OrderBada.domain.jumun.model.dto.DeliveryInfoModifyDto;
import com.farmer.OrderBada.domain.jumun.model.dto.ExcelDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunDetailRequestDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunDetailResponseDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunListResponseDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunPaymentResponseDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunRequestDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunResponseDto;
import com.farmer.OrderBada.domain.jumun.model.dto.ShippingInfoRequestDto;
import com.farmer.OrderBada.domain.jumun.model.entity.Jumun;
import com.farmer.OrderBada.domain.jumun.model.entity.JumunDetail;
import com.farmer.OrderBada.domain.jumun.model.entity.ShippingInfo;
import com.farmer.OrderBada.domain.jumun.model.enums.PaymentState;
import com.farmer.OrderBada.domain.jumun.model.enums.ShippingState;
import com.farmer.OrderBada.domain.jumun.model.repository.JumunDetailRepository;
import com.farmer.OrderBada.domain.jumun.model.repository.JumunRepository;
import com.farmer.OrderBada.domain.jumun.model.repository.ShippingInfoRepository;
import com.farmer.OrderBada.domain.product.model.entity.Product;
import com.farmer.OrderBada.domain.product.model.repository.ProductRepository;
import com.farmer.OrderBada.domain.user.model.entity.User;
import com.farmer.OrderBada.domain.user.service.UserService;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class JumunServiceImpl implements JumunService {

    final String OWNER = "OWNER";

    @Autowired
    JumunDetailRepository jumunDetailRepository;

    @Autowired
    JumunRepository jumunRepository;

    @Autowired
    ShippingInfoRepository shippingInfoRepository;

    @Autowired
    UserService userService;

    @Autowired
    ProductRepository productRepository;

    // <---------------- Buyer API ------------------>

    @Override
    @Transactional
    public Long createJumun(JumunRequestDto jumunRequestDto) {
        // 주문자 정보
        User user = userService.getLoginedUser();

        // 주문상세 존재 체크
        if (jumunRequestDto.getJumunDetailRequestDtoList() == null
                || jumunRequestDto.getJumunDetailRequestDtoList().isEmpty()) {
            throw new IllegalArgumentException("주문 내역이 없습니다.");
        }

        // 주문 내역 검증
        for (JumunDetailRequestDto detailDto : jumunRequestDto.getJumunDetailRequestDtoList()) {

            Product product = productRepository.findByProductId(detailDto.getProductId());

            if (product == null) {
                throw new IllegalArgumentException("존재하지 않는 상품입니다.");
            }

            if (product.getStatus() != 1) {
                throw new IllegalStateException(
                        product.getName() + ": 판매 중인 상품이 아닙니다.");
            }

            if (detailDto.getAmount() == null || detailDto.getAmount() <= 0) {
                throw new IllegalArgumentException("주문 수량이 올바르지 않습니다.");
            }

            if (detailDto.getReceiverName() == null
                    || detailDto.getReceiverName().isBlank()) {
                throw new IllegalArgumentException("받는 사람 이름이 필요합니다.");
            }

            if (detailDto.getReceiverContact() == null
                    || detailDto.getReceiverContact().isBlank()) {
                throw new IllegalArgumentException("받는 사람 연락처가 필요합니다.");
            }

            if (detailDto.getReceiverAddress() == null
                    || detailDto.getReceiverAddress().isBlank()) {
                throw new IllegalArgumentException("배송지 주소가 필요합니다.");
            }
        }

        // 주문 생성
        Jumun jumun = Jumun.builder()
                .buyer(user)
                .date(LocalDateTime.now())
                .build();
        jumunRepository.save(jumun);

        // 주문내역 생성
        for (JumunDetailRequestDto jumunDetailRequestDto : jumunRequestDto.getJumunDetailRequestDtoList()) {
            Product product = productRepository.findByProductId(jumunDetailRequestDto.getProductId());

            JumunDetail jumunDetail = JumunDetail.builder()
                    .jumun(jumun)
                    .senderName(jumunDetailRequestDto.getSenderName())
                    .senderContact(jumunDetailRequestDto.getSenderContact())
                    .receiverName(jumunDetailRequestDto.getReceiverName())
                    .receiverContact(jumunDetailRequestDto.getReceiverContact())
                    .receiverAddress(jumunDetailRequestDto.getReceiverAddress())
                    .receiverAddressDetail(jumunDetailRequestDto.getReceiverAddressDetail())
                    .product(product)
                    .price(product.getPrice())
                    .amount(jumunDetailRequestDto.getAmount())
                    .shippingMessage(jumunDetailRequestDto.getShippingMessage())
                    .entranceInstruction((jumunDetailRequestDto.getEntranceInstruction()))
                    .build();

            jumunDetailRepository.save(jumunDetail);
        }

        return jumun.getJumunId();
    }

    // 주문 리스트 조회

    @Override
    public List<JumunListResponseDto> getJumunList() {
        // 로그인한 유저 확인
        User user = userService.getLoginedUser();

        // 로그인한 유저의 주문리스트 조회
        List<Jumun> jumunList = jumunRepository.findByBuyer_UserIdOrderByDateDesc(user.getUserId());

        // 주문이 없는 경우
        if (jumunList.isEmpty()) {
            return List.of();
        }

        // 주문 번호만 추출
        List<Long> jumunIdList = jumunList.stream().map(Jumun::getJumunId).toList();

        // 주문 상세 일괄 조회
        List<JumunDetail> jumunDetailList = jumunDetailRepository.findByJumun_JumunIdIn(jumunIdList);

        // 주문 아이디별로 주문 상세 묶기
        Map<Long, List<JumunDetail>> jumunDetailMap = jumunDetailList.stream()
                .collect(Collectors.groupingBy(d -> d.getJumun().getJumunId()));

        return jumunList.stream().map(j -> {
            List<JumunDetail> detailList = jumunDetailMap.get(j.getJumunId());

            if (detailList == null || detailList.isEmpty()) {
                log.error("주문 상세 존재하지 않음 : jumunId={}", j.getJumunId());
                throw new IllegalStateException("주문 상세 정보가 없는 주문이 존재합니다.");
            }
            return JumunListResponseDto.toDto(j, detailList);
        }).toList();
    }

    // 주문 조회
    @Override
    public JumunResponseDto getJumun(Long jumunId) {
        // 로그인한 유저 확인
        User user = userService.getLoginedUser();

        // 로그인한 유저가 만든 주문의 아이디인지 확인하면서 조회
        Jumun jumun = jumunRepository.findByJumunId(jumunId);

        if (jumun == null) {
            log.warn("주문 존재하지 않음 : jumunId={}", jumunId);
            throw new IllegalArgumentException("존재하지 않는 주문입니다.");
        }

        if (!jumun.getBuyer().getUserId().equals(user.getUserId())) {
            log.warn("주문 조회 권한 없음 : userId={}, jumunId={}", user.getUserId(), jumunId);
            throw new AccessDeniedException("해당 주문을 조회할 권한이 없습니다.");
        }

        // 주문아이디로 주문상세(들) 조회
        List<JumunDetail> jumunDetailList = jumunDetailRepository.findByJumun_JumunId(jumunId);

        // 존재하지않거나 비어있을 경우
        if (jumunDetailList.isEmpty()) {
            log.error("주문 상세 존재하지 않음 : jumunId={}", jumunId);
            throw new IllegalStateException("주문 상세 정보가 존재하지 않습니다.");
        }

        List<Long> jumunDetailIdList = jumunDetailList.stream().map(JumunDetail::getJumunDetailId).toList();

        List<ShippingInfo> shippingInfoList = shippingInfoRepository
                .findByJumunDetail_JumunDetailIdIn(jumunDetailIdList);

        Map<Long, List<ShippingInfo>> shippingInfoMap = shippingInfoList.stream()
                .collect(Collectors.groupingBy(shippingInfo -> shippingInfo.getJumunDetail().getJumunDetailId()));

        List<JumunDetailResponseDto> jumunDetailResponseDtoList = jumunDetailList.stream().map(detail -> {
            List<ShippingInfo> shippingInfos = shippingInfoMap.getOrDefault(detail.getJumunDetailId(), List.of());
            return JumunDetailResponseDto.toDto(detail, shippingInfos);
        }).toList();

        // DTO로 변환해서 리턴
        return JumunResponseDto.toDto(jumun, jumunDetailResponseDtoList);
    }

    // 주문 취소
    @Override
    @Transactional
    public void cancelJumun(Long jumunId) {
        // 로그인한 유저 확인
        User user = userService.getLoginedUser();

        // 로그인한 유저가 만든 주문의 아이디인지 확인하면서 조회
        Jumun jumun = jumunRepository.findByJumunId(jumunId);

        if (jumun == null) {
            log.warn("주문 존재하지 않음 : jumunId={}", jumunId);
            throw new IllegalArgumentException("존재하지 않는 주문입니다.");
        }

        log.info("주문 취소 요청 : jumunId={}, paymentState={}", jumun.getJumunId(), jumun.getPaymentState());

        if (!jumun.getBuyer().getUserId().equals(user.getUserId())) {
            log.warn("주문 취소 권한 없음 : userId={}, jumunId={}", user.getUserId(), jumunId);
            throw new AccessDeniedException("해당 주문을 취소할 권한이 없습니다.");
        }

        if (PaymentState.CANCELLED.equals(jumun.getPaymentState())) {
            log.warn("이미 취소된 주문 : jumunId={}", jumunId);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 취소 완료된 주문입니다.");
        }

        if (PaymentState.REFUNDED.equals(jumun.getPaymentState())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "환불 완료된 주문은 취소할 수 없습니다.");
        }

        if (PaymentState.PAID.equals(jumun.getPaymentState())) {
            log.warn("이미 결제된 주문 취소 요청 : jumunId={}", jumunId);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 결제된 주문입니다. 판매자에게 문의해주세요.");
        }

        // 주문아이디로 주문상세(들) 조회
        List<JumunDetail> jumunDetailList = jumunDetailRepository.findByJumun_JumunId(jumunId);

        // 존재하지않거나 비어있을 경우
        if (jumunDetailList.isEmpty()) {
            log.error("주문 상세 존재하지 않음 : jumunId={}", jumunId);
            throw new IllegalStateException("주문 상세 정보가 존재하지 않습니다.");
        }

        for (JumunDetail j : jumunDetailList) {
            j.setShippingState(ShippingState.CANCELLED);
        }

        jumun.setPaymentState(PaymentState.CANCELLED);
    }

    @Override
    @Transactional
    public void modifyDeliveryInfo(Long jumunDetailId,
            DeliveryInfoModifyDto deliveryInfoModifyDto) {

        // 로그인한 유저 확인
        User user = userService.getLoginedUser();

        // 주문 상세 조회
        JumunDetail jumunDetail = jumunDetailRepository.findByJumunDetailId(jumunDetailId);

        if (jumunDetail == null) {
            log.warn("주문 상세 존재하지 않음 : jumunDetailId={}", jumunDetailId);
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "존재하지 않는 주문 상세입니다.");
        }

        Jumun jumun = jumunDetail.getJumun();

        // 본인 주문인지 확인
        if (!jumun.getBuyer().getUserId().equals(user.getUserId())) {
            log.warn("배송 정보 수정 권한 없음 : userId={}, jumunDetailId={}",
                    user.getUserId(), jumunDetailId);

            throw new AccessDeniedException(
                    "해당 주문의 배송 정보를 수정할 권한이 없습니다.");
        }

        // 결제 상태 확인
        if (!PaymentState.WAITING.equals(jumun.getPaymentState())) {
            log.warn("배송 정보 수정 불가 상태 : jumunId={}, paymentState={}",
                    jumun.getJumunId(), jumun.getPaymentState());

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "입금 전 주문만 배송 정보를 수정할 수 있습니다.");
        }

        // 배송 상태 확인
        if (!ShippingState.WAITING.equals(jumunDetail.getShippingState())) {
            log.warn("배송 정보 수정 불가 상태 : jumunDetailId={}, shippingState={}",
                    jumunDetailId, jumunDetail.getShippingState());

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "배송 준비가 시작된 주문은 배송정보를 수정할 수 없습니다.");
        }

        // 변경사항이 있는 필드만 수정
        if (deliveryInfoModifyDto.getReceiverName() != null) {
            jumunDetail.setReceiverName(deliveryInfoModifyDto.getReceiverName());
        }

        if (deliveryInfoModifyDto.getReceiverContact() != null) {
            jumunDetail.setReceiverContact(deliveryInfoModifyDto.getReceiverContact());
        }

        if (deliveryInfoModifyDto.getReceiverAddress() != null) {
            jumunDetail.setReceiverAddress(deliveryInfoModifyDto.getReceiverAddress());
        }

        if (deliveryInfoModifyDto.getReceiverAddressDetail() != null) {
            jumunDetail.setReceiverAddressDetail(deliveryInfoModifyDto.getReceiverAddressDetail());
        }

        if (deliveryInfoModifyDto.getShippingMessage() != null) {
            jumunDetail.setShippingMessage(deliveryInfoModifyDto.getShippingMessage());
        }

        if (deliveryInfoModifyDto.getEntranceInstruction() != null) {
            jumunDetail.setEntranceInstruction(deliveryInfoModifyDto.getEntranceInstruction());
        }
    }

    // <---------------- Owner API ------------------>

    @Override
    @Transactional
    public List<JumunPaymentResponseDto> getJumunPaymentList(PaymentState paymentState) {
        // 로그인한 유저 확인
        User user = userService.getLoginedUser();

        // 판매자인지 확인
        if (!OWNER.equals(user.getRole())) {
            throw new AccessDeniedException("주문을 조회할 권한이 없습니다.");
        }

        // 주문리스트 조회
        List<Jumun> jumunList;

        if (paymentState == null) {
            jumunList = jumunRepository.findAllByOrderByDateDesc();
        } else {
            jumunList = jumunRepository.findByPaymentStateOrderByDateAsc(paymentState);
        }

        // 주문이 없는 경우
        if (jumunList.isEmpty()) {
            return List.of();
        }

        // 주문 번호만 추출
        List<Long> jumunIdList = jumunList.stream().map(Jumun::getJumunId).toList();

        // 주문 상세 일괄 조회
        List<JumunDetail> jumunDetailList = jumunDetailRepository.findByJumun_JumunIdIn(jumunIdList);

        // 주문 아이디별로 주문 상세 묶기
        Map<Long, List<JumunDetail>> jumunDetailMap = jumunDetailList.stream()
                .collect(Collectors.groupingBy(d -> d.getJumun().getJumunId()));

        return jumunList.stream().map((j) -> {
            List<JumunDetail> detailList = jumunDetailMap.get(j.getJumunId());

            if (detailList == null || detailList.isEmpty()) {
                log.error("주문 상세 존재하지 않음 : jumunId={}", j.getJumunId());
                throw new IllegalStateException("주문 상세 정보가 없는 주문이 존재합니다.");
            }
            return JumunPaymentResponseDto.toDto(j, detailList);
        }).toList();
    }

    @Override
    @Transactional
    public void confirmPayment(Long jumunId) {
        User user = userService.getLoginedUser();

        if (!OWNER.equals(user.getRole())) {
            throw new AccessDeniedException("주문 상태를 변경할 권한이 없습니다.");
        }

        Jumun jumun = jumunRepository.findByJumunId(jumunId);

        // 없는 주문
        if (jumun == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "주문을 찾을 수 없습니다.");
        }

        if (PaymentState.CANCELLED.equals(jumun.getPaymentState())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "취소된 주문의 결제 상태는 변경할 수 없습니다.");
        } else if (PaymentState.REFUNDED.equals(jumun.getPaymentState())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "환불 처리 된 주문의 결제 상태는 변경할 수 없습니다.");
        } else if (PaymentState.PAID.equals(jumun.getPaymentState())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 처리 완료된 주문입니다.");
        } else if (PaymentState.WAITING.equals(jumun.getPaymentState())) {

            List<JumunDetail> jumunDetailList = jumunDetailRepository.findByJumun_JumunId(jumunId);

            // 주문 상세 존재 여부 확인
            if (jumunDetailList.isEmpty()) {
                log.error("주문 상세 존재하지 않음 : jumunId={}", jumunId);
                throw new IllegalStateException("주문 상세 정보가 존재하지 않습니다.");
            }

            // 결제 상태 변경
            jumun.setPaymentState(PaymentState.PAID);

            // 주문 상세 배송 상태 변경
            for (JumunDetail jumunDetail : jumunDetailList) {
                jumunDetail.setShippingState(ShippingState.PREPARING);
            }
        }
    }

    // 배송 관련 functions
    @Override
    public List<ExcelDto> getJumunListForEmail(List<Long> idList) {

        List<JumunDetail> list = jumunDetailRepository.findByJumunDetailIdIsIn(idList);

        List<ExcelDto> ret = list.stream().map(o -> ExcelDto.toDto(o)).collect(Collectors.toList());

        log.info("택배사 발송용 주문 정보 조회 완료 : 조회 건수={}", ret.size());

        return ret;
    }

    @Override
    @Transactional
    public void registerTrackingNumber(Long jumunDetailId, ShippingInfoRequestDto shippingInfoRequestDto) {
        // 주문번호로 주문 찾아와서 배송상태 상품준비중 -> 배송중 변경

        User user = userService.getLoginedUser();

        if (!OWNER.equals(user.getRole())) {
            throw new AccessDeniedException("권한이 없습니다.");
        }

        JumunDetail jumunDetail = jumunDetailRepository.findByJumunDetailId(jumunDetailId);

        if (jumunDetail == null) {
            log.warn("주문상세 찾을 수 없음 : jumunDetailId -> {}", jumunDetailId);
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "주문상세를 찾을 수 없습니다.");
        }

        Jumun jumun = jumunDetail.getJumun();

        if (PaymentState.WAITING.equals(jumun.getPaymentState())) {
            log.info("결제되지 않은 주문 운송장 등록 시도 : jumunId -> {}", jumun.getJumunId());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "결제되지 않은 주문입니다.");
        } else if (PaymentState.CANCELLED.equals(jumun.getPaymentState())) {
            log.info("취소된 주문 운송장 등록 시도 : jumunId -> {}", jumun.getJumunId());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "취소된 주문입니다.");
        } else if (PaymentState.REFUNDED.equals(jumun.getPaymentState())) {
            log.info("환불된 주문 운송장 등록 시도 : jumunId -> {}", jumun.getJumunId());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "환불된 주문입니다.");
        }

        // 배송 상태 확인
        ShippingState shippingState = jumunDetail.getShippingState();

        if (!ShippingState.PREPARING.equals(shippingState)
                && !ShippingState.PARTIAL_SHIPPING.equals(shippingState)) {
            log.warn("운송장 등록 불가 상태 : jumunDetailId={}, shippingState={}",
                    jumunDetailId, shippingState);

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "운송장을 등록할 수 없는 배송 상태입니다.");
        }

        if (shippingInfoRequestDto.getAmount() == null || shippingInfoRequestDto.getAmount() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "운송장 등록 수량은 1개 이상이어야 합니다.");
        }

        List<ShippingInfo> shippingInfoList = shippingInfoRepository.findByJumunDetail_JumunDetailId(jumunDetailId);

        int total = shippingInfoList.stream().mapToInt(ShippingInfo::getAmount).sum();

        if (total + shippingInfoRequestDto.getAmount() > jumunDetail.getAmount()) {
            log.info("주문 수량보다 초과하여 운송장 등록 시도 : jumunDetailId -> {}", jumunDetailId);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "합계가 주문 수량을 초과합니다.");
        } else if (total + shippingInfoRequestDto.getAmount() == jumunDetail.getAmount()) {
            jumunDetail.setShippingState(ShippingState.SHIPPING);
        } else {
            jumunDetail.setShippingState(ShippingState.PARTIAL_SHIPPING);
        }

        ShippingInfo shippingInfo = ShippingInfo.builder()
                .jumunDetail(jumunDetail)
                .trackingNumber(shippingInfoRequestDto.getTrackingNumber())
                .carrier(shippingInfoRequestDto.getCarrier())
                .amount(shippingInfoRequestDto.getAmount())
                .build();

        shippingInfoRepository.save(shippingInfo);
    }
}
