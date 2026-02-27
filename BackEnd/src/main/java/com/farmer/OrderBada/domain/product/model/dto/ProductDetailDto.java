package com.farmer.OrderBada.domain.product.model.dto;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ProductDetailDto {
    private Long productId;

    // private int storeId;

    // private Store storeName;

    private String name;

    private String imageUrl;

    private String description;

    private int price;

    private int status;

}
