package com.farmer.OrderBada.domain.product.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.farmer.OrderBada.domain.product.model.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByName(String name);

    List<Product> findByStatusIsNot(int status);

    boolean existsByNameAndProductIdIsNot(String name, long productId);

    Product findByProductId(long productId);

    Product findByProductIdAndStatusIsNot(long productId, int status);

}
