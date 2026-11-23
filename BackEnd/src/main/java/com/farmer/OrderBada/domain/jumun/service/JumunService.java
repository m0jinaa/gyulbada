package com.farmer.OrderBada.domain.jumun.service;

import com.farmer.OrderBada.domain.jumun.model.dto.DeliveryInfoModifyDto;
import com.farmer.OrderBada.domain.jumun.model.dto.ExcelDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunListResponseDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunPaymentResponseDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunRequestDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunResponseDto;
import com.farmer.OrderBada.domain.jumun.model.dto.ShippingInfoRequestDto;
import com.farmer.OrderBada.domain.jumun.model.enums.PaymentState;

import java.util.List;

public interface JumunService {
    // Buyer API
    Long createJumun(JumunRequestDto jumunRequestDto);

    List<JumunListResponseDto> getJumunList();

    JumunResponseDto getJumun(Long jumunId);

    void cancelJumun(Long jumunId);

    void modifyDeliveryInfo(Long jumunDetailId, DeliveryInfoModifyDto deliveryInfoModifyDto);

    // Owner API
    List<JumunPaymentResponseDto> getJumunPaymentList(PaymentState paymentState);

    void confirmPayment(Long jumunId);

    List<ExcelDto> getJumunListForEmail(List<Long> idList);

    int setTrackingNumber(Long orderId, List<ShippingInfoRequestDto> shippingInfoRequestList);

}
