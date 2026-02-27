package com.farmer.OrderBada.domain.product.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.farmer.OrderBada.domain.product.model.dto.ProductDto;
import com.farmer.OrderBada.domain.product.model.entity.Product;
import com.farmer.OrderBada.domain.product.model.repository.ProductRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ProductServiceImpl implements ProductService {

    @Autowired
    ProductRepository productRepository;

    @Override
    public List<ProductDto> getProductList() {
        log.info("전체 상품 목록 가져오기 시작");

        List<Product> productList = productRepository.findAll();

        List<ProductDto> productDtoList = new ArrayList<>();

        productList.forEach(p -> productDtoList.add(ProductDto.toDto(p)));

        return productDtoList;
    }

}
