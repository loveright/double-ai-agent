package com.by.ai.transfer.mapper;

import com.by.ai.transfer.model.BbTransferOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
* @author zhouboyang
* @description 针对表【bb_transfer_order(调拨单主表)】的数据库操作Mapper
* @createDate 2026-04-21 21:27:10
* @Entity com.by.ai.transfer.model.BbTransferOrder
*/
@Mapper
public interface BbTransferOrderMapper extends BaseMapper<BbTransferOrder> {

}




