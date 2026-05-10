package com.by.ai.transfer.nodes;

import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.by.ai.transfer.domain.param.TransferOrderParam;
import com.by.ai.transfer.service.TransferOrderService;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/8 20:32
 */
@Slf4j
public class CreateInventoryTransferNode implements NodeAction {

    private final TransferOrderService transferOrderService;

    public CreateInventoryTransferNode(TransferOrderService transferOrderService) {
        this.transferOrderService = transferOrderService;
    }

    /**
     * 业务逻辑
     * 1. 从状态机中取出json串
     * 2. 转成实体对象，然后入库
     * @param state
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String inventoryTransferJsonStr = state.value("inventoryTransferJsonStr", "");
        TransferOrderParam transferOrderParam = JSONUtil.toBean(inventoryTransferJsonStr, TransferOrderParam.class);
        log.info("transferOrderParam =[{}]", transferOrderParam);
        transferOrderService.create(transferOrderParam);
        return Map.of();
    }
}
