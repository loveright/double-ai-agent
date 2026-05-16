package com.by.ai.transfer.service;

import com.by.ai.transfer.domain.param.ProductSaleParam;

public interface ProductSaleService {
    void sale(ProductSaleParam param);

    void approval(Boolean approval, String threadId);
}
