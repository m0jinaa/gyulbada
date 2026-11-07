package com.farmer.OrderBada.domain.jumun.model.dto;

import com.farmer.OrderBada.domain.jumun.model.entity.JumunDetail;
import com.farmer.OrderBada.domain.jumun.model.enums.ShippingState;
import com.farmer.OrderBada.domain.product.model.dto.ProductDto;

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
public class JumunDetailResponseDto {
    private Long jumunDetailId;

    private String receiverName;

    private String receiverContact;

    private String receiverAddress;
    private String receiverAddressDetail;
    private String senderName;
    private String senderContact;

    private ProductDto product;

    private Integer amount;

    private String shippingMessage;

    private ShippingState shippingState;

    public static JumunDetailResponseDto toDto(JumunDetail jumunDetail) {
        return JumunDetailResponseDto.builder()
                .jumunDetailId(jumunDetail.getJumunDetailId())
                .receiverName(jumunDetail.getReceiverName())
                .receiverContact(jumunDetail.getReceiverContact())
                .receiverAddress(jumunDetail.getReceiverAddress())
                .receiverAddressDetail(jumunDetail.getReceiverAddressDetail())
                .senderName(jumunDetail.getSenderName())
                .senderContact(jumunDetail.getSenderContact())
                .product(ProductDto.toDto(jumunDetail.getProduct()))
                .amount(jumunDetail.getAmount())
                .shippingMessage(jumunDetail.getShippingMessage())
                .shippingState(jumunDetail.getShippingState())
                .build();
    }
}
