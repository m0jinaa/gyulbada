package com.farmer.OrderBada.domain.product.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.farmer.OrderBada.domain.product.model.dto.ProductDetailDto;
import com.farmer.OrderBada.domain.product.model.dto.ProductDto;
import com.farmer.OrderBada.domain.product.model.dto.ProductModifyDto;
import com.farmer.OrderBada.domain.product.model.entity.Product;
import com.farmer.OrderBada.domain.product.model.repository.ProductRepository;
import com.farmer.OrderBada.domain.user.model.entity.User;
import com.farmer.OrderBada.domain.user.service.UserService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ProductServiceImpl implements ProductService {

    final String USER_ROLE = "USER";

    @Autowired
    ProductRepository productRepository;

    @Autowired
    UserService userService;

    @Override
    public List<ProductDto> getProductList() {
        log.info("전체 상품 목록 가져오기 시작");

        // 주인은 삭제처리된 상품도 볼 수 있어야하지만 사용자는 삭제처리된 상품은 볼 수 없어야한다.
        // 나중에 Store 추가 시 false 및 주석 제거할 것
        // User user = userService.getLoginedUser();
        // if (false && user.getRole().equals("owner")) {
        // List<Product> productList = productRepository.findByOwner(user);
        // } else {
        // List<Product> productList = productRepository.findByStatusIsNot(-1);
        // }

        List<Product> productList = productRepository.findByStatusIsNot(-1);

        List<ProductDto> productDtoList = new ArrayList<>();

        productList.forEach(p -> productDtoList.add(ProductDto.toDto(p)));

        return productDtoList;
    }

    @Override
    public ProductDetailDto getProductDetail(long productId) {

        Product product = productRepository.findByProductIdAndStatusIsNot(productId, -1);

        if (product != null) {
            ProductDetailDto productDetailDto = ProductDetailDto.toDto(product);

            return productDetailDto;
        } else {
            log.info("판매 종료되었거나 존재하지 않는 상품 상세조회 시도 productId : {}", productId);
            return null;
        }

    }

    @Override
    public int addProduct(ProductDetailDto productDetailDto) {

        User user = userService.getLoginedUser();

        if (USER_ROLE.equals(user.getRole())) {
            log.info("사용자는 상품 추가 불가");
            return -1;
        }

        boolean exist = productRepository.existsByName(productDetailDto.getName());

        if (!exist) {
            Product product = Product.builder()
                    .name(productDetailDto.getName())
                    .imageUrl(productDetailDto.getImageUrl())
                    .price(productDetailDto.getPrice())
                    .description(productDetailDto.getDescription())
                    .status(1)
                    .build();

            productRepository.save(product);
            return 1;
        } else {
            log.info("중복된 상품이름 존재로 상품 저장 실패 productName: {}", productDetailDto.getName());
            return 0;
        }
    }

    @Override
    @Transactional
    public int modifyProduct(long productId, ProductModifyDto productModifyDto) {

        User user = userService.getLoginedUser();

        if (USER_ROLE.equals(user.getRole())) {
            log.info("사용자는 상품 수정 불가");
            return -1;
        }

        Product product = productRepository.findByProductId(productId);

        if (product == null) {
            log.info("상품 존재하지 않음 productId: {}", productId);
            return -2;
        }
        
        if (productModifyDto.getName() != null) {
            boolean exist = productRepository.existsByNameAndProductIdIsNot(productModifyDto.getName(), productId);
            if (exist) {
                log.info("중복된 상품이름 존재로 상품 저장 실패 productName: {}", productModifyDto.getName());
                return 0;
            }

            product.setName(productModifyDto.getName());
        }
        
        if (productModifyDto.getDescription() != null) {
            product.setDescription(productModifyDto.getDescription());
        }
        if (productModifyDto.getPrice() != null) {
            product.setPrice(productModifyDto.getPrice());
        }
        if (productModifyDto.getStatus() != null) {
            product.setStatus(productModifyDto.getStatus());
        }
        if (productModifyDto.getImageUrl() != null) {
            product.setImageUrl(productModifyDto.getImageUrl());
        }

        return 1;
    }

    @Override
    @Transactional
    public int deleteProduct(long productId) {
        log.info("상품 삭제하기지만 주문내역 조회시 표기되어야하기때문에 삭제하지 않고 status를 -1로 바꾼다");
        User user = userService.getLoginedUser();

        if (USER_ROLE.equals(user.getRole())) {
            log.info("사용자는 상품 삭제 불가");
            return -1;
        }

        Product product = productRepository.findByProductId(productId);

        if (product != null) {
            product.setStatus(-1);
            return 1;
        } else {
            log.info("상품 존재하지 않음 productId: {}", productId);
            return 0;
        }
    }

}
