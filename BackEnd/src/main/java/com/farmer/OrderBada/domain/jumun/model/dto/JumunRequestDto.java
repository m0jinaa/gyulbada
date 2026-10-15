package com.farmer.OrderBada.domain.jumun.model.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JumunRequestDto {
    private List<JumunDetailRequestDto> jumunDetailRequestDtoList;
}
