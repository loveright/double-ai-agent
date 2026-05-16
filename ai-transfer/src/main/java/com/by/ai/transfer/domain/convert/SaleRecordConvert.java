package com.by.ai.transfer.domain.convert;

import com.by.ai.transfer.domain.param.ProductSaleParam;
import com.by.ai.transfer.model.BbSalesRecord;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/14 20:28
 */
@Mapper
public interface SaleRecordConvert {

    SaleRecordConvert INSTANCE = Mappers.getMapper(SaleRecordConvert.class);

    BbSalesRecord paramToModel(ProductSaleParam param);

}
