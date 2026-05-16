package com.by.ai.transfer.controller;

import cn.hutool.core.util.IdUtil;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.state.StateSnapshot;
import com.by.ai.common.domain.vo.R;
import com.by.ai.transfer.domain.param.ProductSaleParam;
import com.by.ai.transfer.service.ProductSaleService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/4/27 20:48
 */
@Slf4j
@RestController
@RequestMapping("/saleProduct")
public class SaleProductController {

    @Resource
    private ProductSaleService productSaleService;

    @PostMapping("/sale")
    public R sale(@RequestBody ProductSaleParam param) {
        productSaleService.sale(param);

        return R.success();
    }

    @GetMapping("/approval")
    public R approval(@RequestParam(value = "approval") Boolean approval,
                      @RequestParam(value = "threadId") String threadId) {

        productSaleService.approval(approval, threadId);
        return R.success();
    }
}
