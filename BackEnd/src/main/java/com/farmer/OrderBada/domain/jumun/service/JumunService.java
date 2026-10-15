package com.farmer.OrderBada.domain.jumun.service;

import com.farmer.OrderBada.domain.jumun.model.dto.ExcelDto;
import com.farmer.OrderBada.domain.jumun.model.dto.JumunRequestDto;
import com.farmer.OrderBada.domain.jumun.model.dto.ShippingInfoRequestDto;

import java.sql.SQLException;
import java.util.List;

public interface JumunService {
    //Buyer API
    Long createJumun(JumunRequestDto jumunRequestDto) throws SQLException;
    
    //Owner API
    List<ExcelDto> getJumunListForEmail(List<Long> idList) throws SQLException;

    int setTrackingNumber(long orderId, List<ShippingInfoRequestDto> shippingInfoRequestList) throws SQLException;
    
}
