package com.by.ai.transfer.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.by.ai.transfer.constants.TopicConstant;
import com.by.ai.transfer.domain.convert.SaleRecordConvert;
import com.by.ai.transfer.domain.param.ProductSaleParam;
import com.by.ai.transfer.model.BbInventory;
import com.by.ai.transfer.model.BbSalesRecord;
import com.by.ai.transfer.service.ProductSaleService;
import com.by.ai.transfer.service.base.BbInventoryService;
import com.by.ai.transfer.service.base.BbSalesRecordService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/13 22:44
 */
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
}
