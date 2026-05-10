package com.by.ai.transfer.domain.convert;

import com.by.ai.transfer.domain.param.TransferOrderItemParam;
import com.by.ai.transfer.domain.param.TransferOrderParam;
import com.by.ai.transfer.model.BbTransferOrder;
import com.by.ai.transfer.model.BbTransferOrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface TransferOrderConvert {

    TransferOrderConvert INSTANCE = Mappers.getMapper(TransferOrderConvert.class);

    BbTransferOrder paramToModel(TransferOrderParam param);

    BbTransferOrderItem itemParamToModel(TransferOrderItemParam param);

    List<BbTransferOrderItem> itemParamsToModels(List<TransferOrderItemParam> params);
}
