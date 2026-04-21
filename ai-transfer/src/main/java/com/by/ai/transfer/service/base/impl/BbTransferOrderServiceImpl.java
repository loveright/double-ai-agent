package com.by.ai.transfer.service.base.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.by.ai.transfer.model.BbTransferOrder;
import com.by.ai.transfer.service.base.BbTransferOrderService;
import com.by.ai.transfer.mapper.BbTransferOrderMapper;
import org.springframework.stereotype.Service;

/**
* @author zhouboyang
* @description 针对表【bb_transfer_order(调拨单主表)】的数据库操作Service实现
* @createDate 2026-04-21 21:27:10
*/
@Service
public class BbTransferOrderServiceImpl extends ServiceImpl<BbTransferOrderMapper, BbTransferOrder>
    implements BbTransferOrderService{

}




