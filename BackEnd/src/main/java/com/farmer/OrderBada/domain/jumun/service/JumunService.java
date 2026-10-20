package com.farmer.OrderBada.domain.jumun.service;

import com.farmer.OrderBada.domain.jumun.model.dto.ExcelDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunRequestDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunResponseDto;
import com.farmer.OrderBada.domain.jumun.model.dto.ShippingInfoRequestDto;

import java.sql.SQLException;
import java.util.List;

public interface JumunService {
    // Buyer API
    Long createJumun(JumunRequestDto jumunRequestDto) throws SQLException;

    JumunResponseDto getJumun(Long jumunId);

    // Owner API
    List<ExcelDto> getJumunListForEmail(List<Long> idList) throws SQLException;

    int setTrackingNumber(Long orderId, List<ShippingInfoRequestDto> shippingInfoRequestList) throws SQLException;

}
