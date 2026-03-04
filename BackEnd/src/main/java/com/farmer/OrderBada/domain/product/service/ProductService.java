package com.farmer.OrderBada.domain.product.service;

import java.util.List;

import com.farmer.OrderBada.domain.product.model.dto.ProductDetailDto;
import com.farmer.OrderBada.domain.product.model.dto.ProductDto;

public interface ProductService {

    List<ProductDto> getProductList();

    ProductDetailDto getProductDetail(long productId);

    int addProduct(ProductDetailDto productDetailDto);

    int modifyProduct(ProductDetailDto productDetailDto);

    int deleteProduct(long productId);
}
