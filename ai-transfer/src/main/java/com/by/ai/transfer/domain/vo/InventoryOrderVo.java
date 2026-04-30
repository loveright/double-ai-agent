package com.by.ai.transfer.domain.vo;

import lombok.Data;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/4/28 20:49
 */
@Data
public class InventoryOrderVo {

    /**
     * 产品ID
     */
    private Integer productId;

    /**
     * 产品代码
     */
    private String productCode;

    /**
     * 产品名称
     */
    private String productName;

    /**
     * 年份
     */
    private String year;

    /**
     * 季度
     */
    private Integer quarter;

    /**
     * 总调拨数量
     */
    private Long totalTransferQty;

    /**
     * 源仓库ID
     */
    private Integer sourceWarehouseId;

    /**
     * 源仓库代码
     */
    private String sourceWarehouseCode;

    /**
     * 源仓库名称
     */
    private String sourceWarehouseName;

    /**
     * 目标仓库ID
     */
    private Integer targetWarehouseId;

    /**
     * 目标仓库代码
     */
    private String targetWarehouseCode;

    /**
     * 目标仓库名称
     */
    private String targetWarehouseName;
}
