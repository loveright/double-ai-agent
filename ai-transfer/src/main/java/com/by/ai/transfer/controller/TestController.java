package com.by.ai.transfer.controller;

import com.by.ai.common.domain.vo.R;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/13 21:12
 */
@RestController
public class TestController {

    @Value("${count}")
    private Integer count;

    @GetMapping("/testNacos")
    public R testNacos(){
        return R.success(count);
    }
}
