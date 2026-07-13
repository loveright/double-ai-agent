package com.by.ai.bi.helper.controller;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.by.ai.common.domain.vo.R;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/7/13 19:29
 */
@RestController
@RequestMapping("/genSql")
public class GenSqlController {
    @Resource
    private CompiledGraph graph;

    @GetMapping(value = "/talk")
    public R<Map<String, Object>> talk(@RequestParam String userInput){
        OverAllState overAllState = graph.call(Map.of("userInput", userInput)).get();
        Map<String, Object> data = overAllState.data();
        return R.success(data);
    }
}
