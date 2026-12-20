package com.farmer.OrderBada.domain.jumun.model.dto;

import java.util.List;

import com.farmer.OrderBada.domain.jumun.model.entity.JumunDetail;
import com.farmer.OrderBada.domain.jumun.model.entity.ShippingInfo;
import com.farmer.OrderBada.domain.jumun.model.enums.ShippingState;
import com.farmer.OrderBada.domain.product.model.dto.ProductSummaryDto;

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

    private ProductSummaryDto product;

    private Integer price;

    private Integer amount;

    private String shippingMessage;

    private String entranceInstruction;

    private ShippingState shippingState;

    private List<ShippingInfoResponseDto> shippingInfoList;

    public static JumunDetailResponseDto toDto(JumunDetail jumunDetail, List<ShippingInfo> shippingInfoList) {
        return JumunDetailResponseDto.builder()
                .jumunDetailId(jumunDetail.getJumunDetailId())
                .receiverName(jumunDetail.getReceiverName())
                .receiverContact(jumunDetail.getReceiverContact())
                .receiverAddress(jumunDetail.getReceiverAddress())
                .receiverAddressDetail(jumunDetail.getReceiverAddressDetail())
                .senderName(jumunDetail.getSenderName())
                .senderContact(jumunDetail.getSenderContact())
                .product(ProductSummaryDto.toDto(jumunDetail.getProduct()))
                .price(jumunDetail.getPrice())
                .amount(jumunDetail.getAmount())
                .shippingMessage(jumunDetail.getShippingMessage())
                .entranceInstruction(jumunDetail.getEntranceInstruction())
                .shippingState(jumunDetail.getShippingState())
                .shippingInfoList(shippingInfoList.stream().map(ShippingInfoResponseDto::toDto).toList())
                .build();
    }
}
