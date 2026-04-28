package com.by.ai.transfer.service;

import com.by.ai.transfer.domain.vo.SaleRecordVo;
import org.springframework.stereotype.Service;

import java.util.List;
public interface SaleRecordService {

    List<SaleRecordVo> collectSaleRecordDataByProductId(Integer productId);
}
