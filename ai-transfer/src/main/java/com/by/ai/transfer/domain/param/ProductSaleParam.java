package com.by.ai.transfer.domain.param;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/13 22:35
 */
@Data
public class ProductSaleParam {

    private Integer productId;
    private Integer warehouseId;
    private Integer quantity;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date saleDate;
}
