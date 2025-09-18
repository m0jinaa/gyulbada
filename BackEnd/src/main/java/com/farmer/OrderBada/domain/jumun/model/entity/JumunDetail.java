package com.farmer.OrderBada.domain.jumun.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JumunDetail {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private long jumunDetailId;
    @ManyToOne
    @JoinColumn(name="jumun_id")
    private Jumun jumun;

    private String trackingNumber;
}
