package com.farmer.OrderBada.domain.jumun.model.dto;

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
public class JumunDetailRequestDto {
    private String receiverName;

    private String receiverContact;

    private String receiverAddress;
    private String receiverAddressDetail;
    private String senderName;
    private String senderContact;

    private Long productId;

    private Integer amount;

    private String shippingMessage;

    private String entranceInstruction;
}
