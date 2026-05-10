package com.by.ai.transfer.domain.param;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/8 20:55
 */

import lombok.Data;

@Data
public class TransferOrderItemParam {
    private Integer transferOrderId;
    private Integer productId;
    private Integer transferQuantity;
    private String remark;
}