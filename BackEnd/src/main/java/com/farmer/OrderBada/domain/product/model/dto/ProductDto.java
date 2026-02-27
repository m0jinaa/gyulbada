package com.farmer.OrderBada.domain.product.model.dto;

import com.farmer.OrderBada.domain.product.model.entity.Product;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class ProductDto {
    private Long productId;

    // private int storeId;

    // private Store storeName;

    private String name;

    private String imageUrl;

    private int price;

    private int status;

    public static ProductDto toDto(Product p) {
        return ProductDto.builder()
                .productId(p.getProductId())
                .name(p.getName())
                .imageUrl(p.getImageUrl())
                .price(p.getPrice())
                .status(p.getStatus())
                .build();
    }
}
