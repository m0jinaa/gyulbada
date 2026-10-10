package com.farmer.OrderBada.domain.product.model.dto;

import com.farmer.OrderBada.domain.product.model.entity.Product;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class ProductDetailDto {
    private Long productId;

    // private int storeId;

    // private Store storeName;

    private String name;

    private String imageUrl;

    private String description;

    private int price;

    private int status;

    public static ProductDetailDto toDto(Product p) {
        return ProductDetailDto.builder()
                .productId(p.getProductId())
                .name(p.getName())
                .imageUrl(p.getImageUrl())
                .price(p.getPrice())
                .description(p.getDescription())
                .status(p.getStatus())
                .build();
    }
}
