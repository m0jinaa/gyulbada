package com.farmer.OrderBada.domain.jumun.model.dto;

import com.farmer.OrderBada.domain.jumun.model.entity.JumunDetail;
import lombok.*;

@ToString
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExcelDto {

    String receiverName;
    String receiverPhone;
    String receiverAddress;
    String senderName;
    String senderPhone;
    String senderAddress;
    String productName;
    int productAmount;
    String shippingMessage;


    public static ExcelDto toDto(JumunDetail jumunDetail){
        return ExcelDto.builder().receiverName(jumunDetail.getReceiverName())
                .receiverPhone(jumunDetail.getReceiverContact())
                .receiverAddress(jumunDetail.getReceiverAddress()+" "+ jumunDetail.getReceiverAddressDetail())
                .senderName(jumunDetail.getSenderName())
                .senderPhone(jumunDetail.getSenderContact())
                .senderAddress(jumunDetail.getSenderAddress()+" "+ jumunDetail.getSenderAddressDetail())
                .productName(jumunDetail.getProduct().getName())
                .productAmount(jumunDetail.getAmount())
                .shippingMessage(jumunDetail.getShippingMessage())
                .build();
    }

}
