package com.farmer.OrderBada.domain.product.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.farmer.OrderBada.domain.product.model.dto.ProductDetailDto;
import com.farmer.OrderBada.domain.product.model.dto.ProductDto;
import com.farmer.OrderBada.domain.product.model.dto.ProductModifyDto;
import com.farmer.OrderBada.domain.product.service.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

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
    @Operation(summary = "상품 전체 목록 가져오기", description = "상품 전체 목록 가져오기")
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

    @GetMapping("/{productId}")
    @Operation(summary = "상품 상세 정보 가져오기", description = "상품 상세 정보 가져오기")
    public ResponseEntity<?> getProductDetail(@PathVariable long productId) {

        log.info("====상품 상세 정보 가져오기====");
        HttpStatus status;
        Map<String, Object> resultMap = new HashMap<>();

        try {
            ProductDetailDto productDetailDto = productService.getProductDetail(productId);

            if (productDetailDto != null) {
                status = HttpStatus.OK;
                resultMap.put("product", productDetailDto);
                resultMap.put("message", SUCCESS);
            } else {
                status = HttpStatus.ACCEPTED;
                resultMap.put("message", FAIL);
            }

            log.info("====상품 상세 정보 가져오기 정상 종료====");
        } catch (Exception e) {
            e.printStackTrace();
            log.error("상품 상세 정보 조회 중에 오류 발생", e);
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            resultMap.put("message", e.getMessage());
            log.info("====상품 상세 정보 가져오기 오류 발생으로 종료====");
        }

        return new ResponseEntity<>(resultMap, status);
    }

    @PostMapping
    @Operation(summary = "상품 추가하기", description = "상품 추가하기")
    public ResponseEntity<?> addProduct(@RequestBody ProductDetailDto productDetailDto) {
        // 현재는 한 가게로 운영하지만 나중에 가게를 추가하게되면 상품 등록시 자신의 가게에 등록하게끔 수정해야함.
        // 또 role이 owner인지 확인해야 함

        log.info("====상품 추가하기 시작====");
        log.info("추가하고자하는 상품 : {}", productDetailDto);

        HttpStatus status;
        Map<String, Object> resultMap = new HashMap<>();

        int ret;

        try {
            ret = productService.addProduct(productDetailDto);

            if (ret == 1) {
                status = HttpStatus.OK;
                resultMap.put("message", SUCCESS);
                log.info("====상품 추가하기 정상 종료====");
            } else if (ret == 0) {
                status = HttpStatus.ACCEPTED;
                resultMap.put("message", FAIL);
                log.info("====상품 추가하기 실패로 종료====");
            } else {
                status = HttpStatus.UNAUTHORIZED;
                resultMap.put("message", FAIL);
                log.info("====상품 추가하기 실패로 종료====");
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("상품 추가 중에 오류 발생", e);
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            resultMap.put("message", e.getMessage());
            log.info("====상품 추가하기 오류 발생으로 종료====");
        }

        return new ResponseEntity<>(resultMap, status);
    }

    @PatchMapping("/{productId}")
    @Operation(summary = "상품 정보 수정하기", description = "상품 정보 수정하기")
    public ResponseEntity<?> modifyProduct(@PathVariable Long productId, @RequestBody ProductModifyDto productModifyDto) {
        // 현재는 한 가게로 운영하지만 나중에 가게를 추가하게되면 상품 등록시 자신의 가게에 등록하게끔 수정해야함.
        // 또 role이 owner인지 확인해야 함

        log.info("====상품정보 수정하기 시작====");
        log.info("수정하고자하는 상품 productId : {}", productId);
        log.info("수정하고자하는 상품 정보 : {}", productModifyDto);

        HttpStatus status = HttpStatus.OK;
        Map<String, Object> resultMap = new HashMap<>();

        try {
            int ret = productService.modifyProduct(productId, productModifyDto);

            if (ret == 1) {
                status = HttpStatus.OK;
                resultMap.put("message", SUCCESS);
                log.info("====상품 수정하기 정상 종료====");
            } else if (ret == 0) {
                status = HttpStatus.CONFLICT;
                resultMap.put("message", "중복된 상품이름 존재");
                log.info("====상품 수정하기 실패로 종료====");
            } else if (ret == -1) {
                status = HttpStatus.FORBIDDEN;
                resultMap.put("message", "권한이 없습니다.");
                log.info("====상품 수정하기 실패로 종료====");
            } else if (ret == -2) {
                status = HttpStatus.NOT_FOUND;
                resultMap.put("message", "상품이 존재하지 않습니다.");
                log.info("====상품 수정하기 실패로 종료====");
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("상품 수정 중에 오류 발생", e);
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            resultMap.put("message", e.getMessage());
            log.info("====상품 수정하기 오류 발생으로 종료====");
        }

        return new ResponseEntity<>(resultMap, status);
    }

    @DeleteMapping("/{productId}")
    @Operation(summary = "상품 삭제하기", description = "상품 삭제하기")
    public ResponseEntity<?> deleteProduct(@PathVariable long productId) {
        // 현재는 한 가게로 운영하지만 나중에 가게를 추가하게되면 상품 등록시 자신의 가게에 등록하게끔 수정해야함.
        // 또 role이 owner인지 확인해야 함

        log.info("====상품 삭제하기 시작====");
        log.info("삭제하고자하는 상품 productId : {}", productId);

        HttpStatus status;
        Map<String, Object> resultMap = new HashMap<>();
        int ret;

        try {
            ret = productService.deleteProduct(productId);
            if (ret == 1) {
                status = HttpStatus.OK;
                resultMap.put("message", SUCCESS);
                log.info("====상품 삭제하기 정상 종료====");
            } else if (ret == 0) {
                status = HttpStatus.ACCEPTED;
                resultMap.put("message", FAIL);
                log.info("====상품 삭제하기 실패로 종료====");
            } else {
                status = HttpStatus.UNAUTHORIZED;
                resultMap.put("message", FAIL);
                log.info("====상품 삭제하기 실패로 종료====");
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("상품 삭제 중에 오류 발생", e);
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            resultMap.put("message", e.getMessage());
            log.info("====상품 삭제하기 오류 발생으로 종료====");
        }

        return new ResponseEntity<>(resultMap, status);
    }
}