package com.by.ai.transfer.service.impl;

import cn.hutool.core.util.IdUtil;
import com.by.ai.transfer.domain.convert.TransferOrderConvert;
import com.by.ai.transfer.domain.param.TransferOrderParam;
import com.by.ai.transfer.model.BbTransferOrder;
import com.by.ai.transfer.model.BbTransferOrderItem;
import com.by.ai.transfer.service.TransferOrderService;
import com.by.ai.transfer.service.base.BbTransferOrderItemService;
import com.by.ai.transfer.service.base.BbTransferOrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/10 9:56
 */
@Service
public class TransferOrderServiceImpl implements TransferOrderService {

    @Resource
    private BbTransferOrderService bbTransferOrderService;

    @Resource
    private BbTransferOrderItemService bbTransferOrderItemService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(TransferOrderParam transferOrderParam) {
        transferOrderParam.setOrderNo(IdUtil.simpleUUID());
        BbTransferOrder bbTransferOrder = TransferOrderConvert.INSTANCE.paramToModel(transferOrderParam);
        bbTransferOrderService.save(bbTransferOrder);

        // 子单转换
        List<BbTransferOrderItem> bbTransferOrderItems = TransferOrderConvert.INSTANCE.itemParamsToModels(transferOrderParam.getItems());
        bbTransferOrderItems.forEach(item -> {
            item.setTransferOrderId(bbTransferOrder.getId());
        });
        bbTransferOrderItemService.saveBatch(bbTransferOrderItems);
    }
}
