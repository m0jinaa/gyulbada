package com.farmer.OrderBada.domain.jumun.model.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.farmer.OrderBada.domain.jumun.model.entity.Jumun;
import com.farmer.OrderBada.domain.jumun.model.entity.JumunDetail;
import com.farmer.OrderBada.domain.jumun.model.enums.PaymentState;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JumunPaymentResponseDto {
    private Long jumunId;
    private String buyerName;
    private PaymentState paymentState;
    private int totalPrice;
    private LocalDateTime createdAt;

    public static JumunPaymentResponseDto toDto(Jumun jumun, List<JumunDetail> jumunDetailList) {
        return JumunPaymentResponseDto.builder()
                .jumunId(jumun.getJumunId())
                .buyerName(jumun.getBuyer().getName())
                .paymentState(jumun.getPaymentState())
                .totalPrice(
                        jumunDetailList.stream().mapToInt((j) -> (j.getAmount()) * (j.getPrice())).sum())
                .createdAt(jumun.getDate())
                .build();
    }
}
