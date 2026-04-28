package com.by.ai.transfer.nodes;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.by.ai.transfer.domain.vo.SaleRecordVo;
import com.by.ai.transfer.model.BbInventory;
import com.by.ai.transfer.service.SaleRecordService;
import com.by.ai.transfer.service.base.BbInventoryService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/**
 * @author zhouboyang
 * @description: 收集销售数据
 * @date 2026/4/23 21:17
 */
@Slf4j
public class CollectSaleRecordNode implements NodeAction {

    private final SaleRecordService saleRecordService;
    private final BbInventoryService bbInventoryService;

    public CollectSaleRecordNode(SaleRecordService saleRecordService, BbInventoryService bbInventoryService) {
        this.saleRecordService = saleRecordService;
        this.bbInventoryService = bbInventoryService;
    }


    /**
     * 编写实际业务逻辑
     * 1. 从状态机获取商品id
     * 2. 写sql去查询对应的历史销售数据
     * 维度：年份、季度、仓库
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
        List<SaleRecordVo> saleRecordVos = saleRecordService.collectSaleRecordDataByProductId(Integer.parseInt(productId));
        String saleRecordData = JSONUtil.toJsonStr(saleRecordVos);
        log.info("saleRecordData=[{}]", saleRecordData);

        List<BbInventory> inventoryList = bbInventoryService.list(Wrappers.lambdaQuery(BbInventory.class).eq(BbInventory::getProductId, productId));
        String nowProductInventoryData = JSONUtil.toJsonStr(inventoryList);
        log.info("nowProductInventoryData=[{}]", nowProductInventoryData);

        return Map.of("saleRecordData", saleRecordData,
                    "nowProductInventoryData",nowProductInventoryData);
    }
}
