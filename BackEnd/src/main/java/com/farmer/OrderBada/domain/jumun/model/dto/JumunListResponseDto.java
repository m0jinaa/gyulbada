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
public class JumunListResponseDto {
    private Long jumunId;
    private LocalDateTime createdAt;

    private String representativeSummary;
    private Integer totalAmount;

    private PaymentState paymentState;

    public static JumunListResponseDto toDto(Jumun jumun, List<JumunDetail> jumunDetailList) {
        String representativeSummary = jumunDetailList.get(0)
                .getProduct()
                .getName();

        if (jumunDetailList.size() > 1) {
            representativeSummary += " 외 "
                    + (jumunDetailList.size() - 1)
                    + "건";
        }
        return JumunListResponseDto.builder()
                .jumunId(jumun.getJumunId())
                .createdAt(jumun.getDate())
                .representativeSummary(representativeSummary)
                .totalAmount(jumunDetailList.stream().mapToInt(JumunDetail::getAmount).sum())
                .paymentState(jumun.getPaymentState())
                .build();
    }
}