package com.farmer.OrderBada.domain.product.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class Product {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long productId;

    // @ManyToOne
    // @JoinColumn(name="store_id")
    // private Store store;

    private String name;

    private String imageUrl;

    private String description;

    private int price;

    private int status;
    // -1: 판매종료, 0: 품절, 1: 판매중
}
