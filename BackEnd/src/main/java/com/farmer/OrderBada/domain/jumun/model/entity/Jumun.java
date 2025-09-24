package com.farmer.OrderBada.domain.jumun.model.entity;

import com.farmer.OrderBada.domain.user.model.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Jumun {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long jumunId;

    @ManyToOne
    @JoinColumn(name = "userId")
    private User buyer;

    private LocalDateTime date;
}
