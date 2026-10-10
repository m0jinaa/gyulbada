package com.farmer.OrderBada.domain.product.model.dto;

import com.farmer.OrderBada.domain.product.model.entity.Product;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class ProductModifyDto {

    private String name;

    private String imageUrl;

    private String description;

    private Integer price;

    private Integer status;

    public static ProductModifyDto toDto(Product p) {
        return ProductModifyDto.builder()
                .name(p.getName())
                .imageUrl(p.getImageUrl())
                .price(p.getPrice())
                .description(p.getDescription())
                .status(p.getStatus())
                .build();
    }
}
