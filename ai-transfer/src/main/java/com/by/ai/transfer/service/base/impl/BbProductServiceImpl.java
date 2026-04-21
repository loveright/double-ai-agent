package com.by.ai.transfer.service.base.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.by.ai.transfer.model.BbProduct;
import com.by.ai.transfer.service.base.BbProductService;
import com.by.ai.transfer.mapper.BbProductMapper;
import org.springframework.stereotype.Service;

/**
* @author zhouboyang
* @description 针对表【bb_product(商品信息表)】的数据库操作Service实现
* @createDate 2026-04-21 21:27:10
*/
@Service
public class BbProductServiceImpl extends ServiceImpl<BbProductMapper, BbProduct>
    implements BbProductService{

}




