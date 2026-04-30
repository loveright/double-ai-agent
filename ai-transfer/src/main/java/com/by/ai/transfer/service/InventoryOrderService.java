package com.by.ai.transfer.service;

import com.by.ai.transfer.domain.vo.InventoryOrderVo;

import java.util.List;

public interface InventoryOrderService {
    List<InventoryOrderVo> collectInventoryOrderDataByProductId(Integer productId);
}
