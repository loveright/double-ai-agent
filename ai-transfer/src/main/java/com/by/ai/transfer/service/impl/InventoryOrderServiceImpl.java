package com.by.ai.transfer.service.impl;

import com.by.ai.transfer.dao.InventoryOrderDao;
import com.by.ai.transfer.domain.vo.InventoryOrderVo;
import com.by.ai.transfer.service.InventoryOrderService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/4/28 20:27
 */
@Service
@Slf4j
public class InventoryOrderServiceImpl implements InventoryOrderService {

    @Resource
    private InventoryOrderDao inventoryOrderDao;

    @Override
    public List<InventoryOrderVo> collectInventoryOrderDataByProductId(Integer productId) {
        return inventoryOrderDao.collectInventoryOrderDataByProductId(productId);
    }

}
