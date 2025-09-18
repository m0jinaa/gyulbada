package com.farmer.OrderBada.domain.jumun.service;

import com.farmer.OrderBada.domain.jumun.model.dto.ExcelDto;
import com.farmer.OrderBada.domain.jumun.model.entity.Jumun;
import com.farmer.OrderBada.domain.jumun.model.entity.JumunDetail;
import com.farmer.OrderBada.domain.jumun.model.repository.JumunDetailRepository;
import com.farmer.OrderBada.domain.jumun.model.repository.JumunRepository;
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
    JumunRepository jumunRepository;

    @Autowired
    JumunDetailRepository jumunDetailRepository;

    @Override
    public List<ExcelDto> getJumunListForEmail(List<Long> idList) {

        List<Jumun> list = jumunRepository.findByJumunIdIsIn(idList);

        List<ExcelDto> ret = list.stream().map(o -> ExcelDto.toDto(o)).collect(Collectors.toList());

        log.info("조회한 주문 정보:{}",ret);
        return ret;
    }

    @Override
    @Transactional
    public boolean setTrackingNumber(long jumunId, List<String> trackingNumberList) throws SQLException {
        //주문번호로 주문 찾아와서 배송상태 상품준비중 -> 배송중 변경
        setState(jumunId,"배송중");

        //주문번호로 운송장 등록

        try{
            //해당하는 주문 찾기
            Jumun jumun = jumunRepository.searchByJumunId(jumunId);

            JumunDetail jumunDetail;

            //주문 당 박스 수에 맞춰서 운송장 번호 등록
            for(String trackingNumber : trackingNumberList){
                jumunDetail = JumunDetail.builder().jumun(jumun).trackingNumber(trackingNumber).build();

                jumunDetailRepository.save(jumunDetail);
            }
        }
        catch(Exception e){
            log.error("운송장번호 등록 과정에서 오류 : jumunId -> {}",jumunId);
            return false;
        }

        return true;
    }

    public boolean setState(long jumunId, String state) throws SQLException{
        //주문번호로 주문 찾아와서 배송상태 변경
        Jumun jumun = jumunRepository.searchByJumunId(jumunId);

        jumun.setState(state);

        jumunRepository.save(jumun);

        return true;
    }

}
