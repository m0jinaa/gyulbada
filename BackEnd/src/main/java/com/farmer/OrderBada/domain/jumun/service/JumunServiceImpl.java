package com.farmer.OrderBada.domain.jumun.service;

import com.farmer.OrderBada.domain.jumun.model.dto.ExcelDto;
import com.farmer.OrderBada.domain.jumun.model.entity.JumunDetail;
import com.farmer.OrderBada.domain.jumun.model.entity.ShippingInfo;
import com.farmer.OrderBada.domain.jumun.model.repository.JumunDetailRepository;
import com.farmer.OrderBada.domain.jumun.model.repository.ShippingInfoRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class JumunServiceImpl implements JumunService {

    @Autowired
    JumunDetailRepository jumunDetailRepository;
    @Autowired
    ShippingInfoRepository shippingInfoRepository;

    @Override
    public List<ExcelDto> getJumunListForEmail(List<Long> idList) {

        List<JumunDetail> list = jumunDetailRepository.findByJumunDetailIdIsIn(idList);

        List<ExcelDto> ret = list.stream().map(o -> ExcelDto.toDto(o)).collect(Collectors.toList());

        log.info("조회한 주문 정보:{}",ret);
        return ret;
    }

    @Override
    @Transactional
    public boolean setTrackingNumber(long jumunDetailId, List<String> trackingNumberList) throws SQLException {
        //주문번호로 주문 찾아와서 배송상태 상품준비중 -> 배송중 변경
        try {
            setState(jumunDetailId, "배송중");
        }
        catch(Exception e){
            log.error("배송상태 변경 과정에서 오류 : jumunDetailId -> {}",jumunDetailId);
        }

        //주문번호로 운송장 등록

        try{
            //해당하는 주문 찾기
            JumunDetail jumunDetail = jumunDetailRepository.searchByJumunDetailId(jumunDetailId);

            ShippingInfo shippingInfo;

            //주문 당 박스 수에 맞춰서 운송장 번호 등록
            for(String trackingNumber : trackingNumberList){
                shippingInfo = ShippingInfo.builder().jumunDetail(jumunDetail).trackingNumber(trackingNumber).build();

                shippingInfoRepository.save(shippingInfo);
            }
        }
        catch(Exception e){
            log.error("운송장번호 등록 과정에서 오류 : jumunDetailId -> {}",jumunDetailId);
            return false;
        }

        return true;
    }

    private void setState(long jumunDetailId, String state) throws SQLException{
        //주문번호로 주문 찾아와서 배송상태 변경
        JumunDetail jumunDetail = jumunDetailRepository.searchByJumunDetailId(jumunDetailId);

        jumunDetail.setState(state);

        jumunDetailRepository.save(jumunDetail);
    }

}
