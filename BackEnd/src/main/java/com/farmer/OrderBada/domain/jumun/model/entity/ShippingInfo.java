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
    private Long shippingInfoId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "jumunDetailId")
    private JumunDetail jumunDetail;
    private String carrier;
    private String trackingNumber;
    private int amount;
}
