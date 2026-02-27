package com.farmer.OrderBada.domain.product.service;

import java.util.List;

import com.farmer.OrderBada.domain.product.model.dto.ProductDto;

public interface ProductService {

    List<ProductDto> getProductList();

    boolean addProduct(ProductDto productDto);

}
