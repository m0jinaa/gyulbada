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
import lombok.ToString;

@ToString
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JumunResponseDto {
    private Long jumunId;
    private List<JumunDetailResponseDto> jumunDetailResponseDtoList;
    private LocalDateTime createdAt;
    private PaymentState paymentState;

    public static JumunResponseDto toDto(Jumun jumun, List<JumunDetail> jumunDetailList) {
        return JumunResponseDto.builder()
                .jumunId(jumun.getJumunId())
                .createdAt(jumun.getDate())
                .jumunDetailResponseDtoList(
                        jumunDetailList.stream().map(JumunDetailResponseDto::toDto).toList())
                .paymentState(jumun.getPaymentState())
                .build();
    }
}