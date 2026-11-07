package com.farmer.OrderBada.domain.product.model.dto;

import com.farmer.OrderBada.domain.product.model.entity.Product;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class ProductSummaryDto {
    private Long productId;

    private String name;

    private String imageUrl;

    private Integer price;

    public static ProductSummaryDto toDto(Product p) {
        return ProductSummaryDto.builder()
                .productId(p.getProductId())
                .name(p.getName())
                .imageUrl(p.getImageUrl())
                .price(p.getPrice())
                .build();
    }
}
