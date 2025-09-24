package com.farmer.OrderBada.domain.jumun.model.repository;

import com.farmer.OrderBada.domain.jumun.model.entity.Jumun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JumunRepository extends JpaRepository<Jumun,Long> {


    Jumun searchByJumunId(long jumunId);
}
