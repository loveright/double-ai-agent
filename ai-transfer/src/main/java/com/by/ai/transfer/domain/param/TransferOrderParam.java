package com.by.ai.transfer.domain.param;

import lombok.Data;

import java.util.List;

@Data
public class TransferOrderParam {

    private String orderNo;

    private Integer sourceWarehouseId;

    private Integer targetWarehouseId;

    private Integer status;

    private Integer transferType;

    private String transferDate;

    private String comment;

    private String createdBy;

    private List<TransferOrderItemParam> items;
}