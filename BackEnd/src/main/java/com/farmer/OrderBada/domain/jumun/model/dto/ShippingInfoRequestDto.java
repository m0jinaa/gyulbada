package com.farmer.OrderBada.domain.jumun.model.dto;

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
public class ShippingInfoRequestDto {
    private String trackingNumber;
    private String carrier;
    private int amount;

}