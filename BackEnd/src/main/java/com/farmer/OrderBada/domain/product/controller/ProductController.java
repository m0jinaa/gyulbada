package com.farmer.OrderBada.domain.product.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.farmer.OrderBada.domain.product.model.dto.ProductDto;
import com.farmer.OrderBada.domain.product.service.ProductService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@Slf4j
@Tag(name = "상품 관련 API", description = "상품 등록, 조회, 수정, 삭제와 관련된 API 제공")
@RequestMapping("/product")
public class ProductController {
    private final String SUCCESS = "Success";
    private final String FAIL = "Fail";

    @Autowired
    ProductService productService;

    @GetMapping
    public ResponseEntity<?> getProductList() {
        // 검색 기능도 여기서 같이 할것인지 정할 것

        log.info("====상품 전체 목록 가져오기====");
        HttpStatus status;
        Map<String, Object> resultMap = new HashMap<>();

        try {
            List<ProductDto> list = productService.getProductList();

            status = HttpStatus.OK;
            resultMap.put("productList", list);
            resultMap.put("message", SUCCESS);

            log.info("====상품 전체 목록 가져오기 정상 종료====");
        } catch (Exception e) {
            e.printStackTrace();
            log.error("상품목록 조회 중에 오류 발생", e);
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            resultMap.put("message", e.getMessage());
            log.info("====상품 전체 목록 가져오기 오류 발생으로 종료====");
        }

        return new ResponseEntity<>(resultMap, status);

    }

}
