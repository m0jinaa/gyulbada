package com.farmer.OrderBada.domain.jumun.model.dto;

import com.farmer.OrderBada.domain.jumun.model.entity.ShippingInfo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class ShippingInfoResponseDto {
    private String trackingNumber;
    private String carrier;
    private int amount;

    public static ShippingInfoResponseDto toDto(ShippingInfo shippingInfo) {
        return ShippingInfoResponseDto.builder()
                .trackingNumber(shippingInfo.getTrackingNumber())
                .carrier(shippingInfo.getCarrier())
                .amount(shippingInfo.getAmount())
                .build();
    }
}