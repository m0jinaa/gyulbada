package com.farmer.OrderBada.domain.jumun.service;

import com.farmer.OrderBada.domain.jumun.model.dto.ExcelDto;

import java.sql.SQLException;
import java.util.List;
public interface JumunService {
    List<ExcelDto> getJumunListForEmail(List<Long> idList) throws SQLException;
    boolean setTrackingNumber(long orderId, List<String> trackingNumberList) throws SQLException;
}
