
package com.farmer.OrderBada.domain.jumun.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class ShippingInfoRequestDto {

    @NotBlank(message = "운송장 번호를 입력해주세요.")
    private String trackingNumber;

    @NotBlank(message = "택배사를 입력해주세요.")
    private String carrier;

    @NotNull(message = "운송장 등록 수량을 입력해주세요.")
    @Min(value = 1, message = "운송장 등록 수량은 1개 이상이어야 합니다.")
    private Integer amount;
}
