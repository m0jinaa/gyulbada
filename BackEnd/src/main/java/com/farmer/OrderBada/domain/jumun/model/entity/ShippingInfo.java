package com.farmer.OrderBada.domain.jumun.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShippingInfo {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    Long shippingInfoId;
    @ManyToOne
    @JoinColumn(name = "jumunDetailId")
    JumunDetail jumunDetail;
    private String trackingNumber;
}
