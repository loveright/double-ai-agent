package com.by.ai.transfer.nodes;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.by.ai.transfer.domain.vo.InventoryOrderVo;
import com.by.ai.transfer.service.InventoryOrderService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/4/28 20:09
 */
@Slf4j
public class CollectInventoryOrderNode implements NodeAction {

    private final InventoryOrderService inventoryOrderService;

    public CollectInventoryOrderNode(InventoryOrderService inventoryOrderService) {
        this.inventoryOrderService = inventoryOrderService;
    }

    /**
     * 编写实际业务逻辑
     * 1. 从状态机获取商品id
     * 2. 写sql去查询对应的历史销售数据
     * 维度：年份、季度、仓库、商品
     * 3. 写sql查询商品剩余库存
     *
     * @param state
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String productId = state.value("productId", "");
        if (StrUtil.isBlank(productId)) {
            return Map.of();
        }
        List<InventoryOrderVo> inventoryOrderVos = inventoryOrderService.collectInventoryOrderDataByProductId(Integer.parseInt(productId));
        String inventoryOrderData = JSONUtil.toJsonStr(inventoryOrderVos);
        log.info("inventoryOrderData=[{}]", inventoryOrderData);

        return Map.of("inventoryOrderData", inventoryOrderData);
    }
}
