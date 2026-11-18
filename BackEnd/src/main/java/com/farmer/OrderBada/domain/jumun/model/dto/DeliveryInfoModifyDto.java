package com.farmer.OrderBada.domain.jumun.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class DeliveryInfoModifyDto {

    private String receiverName;
    private String receiverContact;
    private String receiverAddress;
    private String receiverAddressDetail;
    private String shippingMessage;
    private String entranceInstruction;
}
