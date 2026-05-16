package com.by.ai.transfer.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.state.StateSnapshot;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.by.ai.common.domain.vo.R;
import com.by.ai.transfer.constants.TopicConstant;
import com.by.ai.transfer.domain.convert.SaleRecordConvert;
import com.by.ai.transfer.domain.param.ProductSaleParam;
import com.by.ai.transfer.model.BbInventory;
import com.by.ai.transfer.model.BbSalesRecord;
import com.by.ai.transfer.service.ProductSaleService;
import com.by.ai.transfer.service.base.BbInventoryService;
import com.by.ai.transfer.service.base.BbSalesRecordService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/13 22:44
 */
@Slf4j
@RefreshScope // nacos动态刷新
@Service
public class ProductSaleServiceImpl implements ProductSaleService {

    @Resource
    private BbSalesRecordService bbSalesRecordService;

    @Resource
    private BbInventoryService bbInventoryService;

    @Value("${threshold.productCount}")
    private Integer threshold;

    @Resource
    private KafkaTemplate kafkaTemplate;

    @Resource
    private CompiledGraph graph;


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void sale(ProductSaleParam param) {

        // 1.保存一个销售记录
        BbSalesRecord bbSalesRecord = SaleRecordConvert.INSTANCE.paramToModel(param);
        bbSalesRecordService.save(bbSalesRecord);
        // 2.更新库存信息
        bbInventoryService.update(Wrappers.lambdaUpdate(BbInventory.class)
                .eq(BbInventory::getProductId,param.getProductId())
                .eq(BbInventory::getWarehouseId,param.getWarehouseId())
                .setSql("quantity=quantity-"+param.getQuantity()));
        // 3.判断商品剩余数量是否达到阈值，若没有达到阈值则直接结束，反之则发送消息给kafka
        BbInventory inventory = bbInventoryService.getOne(Wrappers.lambdaQuery(BbInventory.class)
                .eq(BbInventory::getProductId, param.getProductId())
                .eq(BbInventory::getWarehouseId, param.getWarehouseId()));
        if (inventory.getQuantity().intValue() > threshold) {
            return;
        }

        // 发送消息给kafka,让AI分析生成调拨方案
        kafkaTemplate.send(TopicConstant.PRODUCT_SALE_TOPIC, JSONUtil.toJsonStr(param));
    }

    @Override
    public void approval(Boolean approval, String threadId) {
        try {
            // 传入线程id是为了进行对话隔离，让Agent知道我们要去处理哪个对话
            RunnableConfig config = RunnableConfig.builder().threadId(threadId).build();
            StateSnapshot stateSnapshot = graph.getState(config);
            OverAllState state = stateSnapshot.state();
            log.info("stateSnapshot state = [{}]", state);
            // 通知工作流，进行激活
            state.withResume();
            Map<String, Object> map = new HashMap<>();
            map.put("approval", approval);
            // 向人类反馈data中设置map
            state.withHumanFeedback(new OverAllState.HumanFeedback(map, ""));
            OverAllState overAllState = graph.call(state, config).get();
            Map<String, Object> data = overAllState.data();
        } catch (Exception e) {
            log.error("error msg=[{}]", e.getMessage());
        }
    }
}
