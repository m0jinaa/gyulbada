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

    @Override
    public boolean addProduct(ProductDto productDto) {

        boolean exist = productRepository.existsByName(productDto.getName());

        if (!exist) {
            Product product = Product.builder()
                    .name(productDto.getName())
                    .imageUrl(productDto.getImageUrl())
                    .price(productDto.getPrice())
                    .status(1)
                    .build();

            productRepository.save(product);
            return true;
        } else  {
            log.info("중복된 상품이름 존재로 상품 저장 실패 productName: {}", productDto.getName());
            return false;
        }
    }

}
