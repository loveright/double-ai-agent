package com.by.ai.transfer.domain.vo;

import lombok.Data;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/4/23 22:32
 */
@Data
public class SaleRecordVo {

    private Integer productId;
    private String productCode;
    private String productName;
    private String year;
    private Integer quarter;
    private Integer warehouseId;
    private String warehouseCode;
    private Long totalSaleQty;
}
