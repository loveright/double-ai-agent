package com.by.ai.transfer.service.impl;

import com.by.ai.transfer.dao.SaleRecordDao;
import com.by.ai.transfer.domain.vo.SaleRecordVo;
import com.by.ai.transfer.service.SaleRecordService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/4/23 21:33
 */
@Slf4j
@Service
public class SaleRecordServiceImpl implements SaleRecordService {

    @Resource
    private SaleRecordDao saleRecordDao;

    @Override
    public List<SaleRecordVo> collectSaleRecordDataByProductId(Integer productId) {
        return saleRecordDao.collectSaleRecordDataByProductId(productId);
    }
}
