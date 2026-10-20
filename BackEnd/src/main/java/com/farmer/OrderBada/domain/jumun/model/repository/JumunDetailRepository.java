package com.farmer.OrderBada.domain.jumun.model.repository;

import com.farmer.OrderBada.domain.jumun.model.entity.JumunDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JumunDetailRepository extends JpaRepository<JumunDetail, Long> {
    List<JumunDetail> findByJumunDetailIdIsIn(List<Long> idList);

    JumunDetail findByJumunDetailId(Long jumunDetailId);

    List<JumunDetail> findByJumun_JumunId(Long jumunId);

    List<JumunDetail> findByJumun_JumunIdIn(List<Long> jumunIdList);

}