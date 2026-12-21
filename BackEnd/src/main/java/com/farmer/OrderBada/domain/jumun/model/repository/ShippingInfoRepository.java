package com.farmer.OrderBada.domain.jumun.model.repository;

import com.farmer.OrderBada.domain.jumun.model.entity.ShippingInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShippingInfoRepository extends JpaRepository<ShippingInfo, Long> {
    List<ShippingInfo> findByJumunDetail_JumunDetailId(long jumunDetailId);

    List<ShippingInfo> findByJumunDetail_JumunDetailIdIn(List<Long> jumunDetailIdList);
}
