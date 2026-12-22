package com.farmer.OrderBada.domain.jumun.model.entity;

import com.farmer.OrderBada.domain.jumun.model.enums.ShippingState;
import com.farmer.OrderBada.domain.product.model.entity.Product;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JumunDetail {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private long jumunDetailId;
    @ManyToOne
    @JoinColumn(name = "jumunId")
    private Jumun jumun;
    private String receiverName;

    private String receiverContact;

    private String receiverAddress;
    private String receiverAddressDetail;
    private String senderName;
    private String senderContact;
    private String senderAddress;
    private String senderAddressDetail;

    @ManyToOne
    @JoinColumn(name = "productId")
    private Product product;

    private int price;

    @NotNull
    @Min(1)
    private Integer amount;

    private String shippingMessage;

    private String entranceInstruction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ShippingState shippingState = ShippingState.WAITING;
}
