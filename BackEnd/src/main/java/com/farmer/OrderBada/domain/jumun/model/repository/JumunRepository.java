package com.farmer.OrderBada.domain.jumun.model.repository;

import com.farmer.OrderBada.domain.jumun.model.entity.Jumun;
import com.farmer.OrderBada.domain.jumun.model.enums.PaymentState;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JumunRepository extends JpaRepository<Jumun, Long> {

    Jumun findByJumunId(Long jumunId);

    List<Jumun> findByBuyer_UserIdOrderByDateDesc(Long userId);

    // owner API
    List<Jumun> findAllByOrderByDateDesc();

    List<Jumun> findByPaymentStateOrderByDateAsc(PaymentState paymentState);
}
