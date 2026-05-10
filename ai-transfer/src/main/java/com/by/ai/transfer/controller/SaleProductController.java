package com.by.ai.transfer.controller;

import cn.hutool.core.util.IdUtil;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.state.StateSnapshot;
import com.by.ai.common.domain.vo.R;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    private CompiledGraph graph;

    @GetMapping("/sale")
    public Map<String, Object> sale(@RequestParam String productId) {
        String threadId = IdUtil.simpleUUID();
        RunnableConfig config = RunnableConfig.builder().threadId(threadId).build();
        OverAllState overAllState = graph.call(Map.of("productId", productId, "threadId", threadId), config).get();

        return overAllState.data();
    }

    @GetMapping("/approval")
    public R approval(@RequestParam(value = "approval") Boolean approval,
                      @RequestParam(value = "threadId") String threadId) {

        try {
            // 传入线程id是为了进行对话隔离，让Agent知道我们要去处理哪个对话
            RunnableConfig config = RunnableConfig.builder().threadId(threadId).build();
            StateSnapshot stateSnapshot = graph.getState(config);
            OverAllState state = stateSnapshot.state();
            log.info("stateSnapshot state = [{}]", state);
            // 通知工作流，进行激活
            state.withoutResume();
            Map<String, Object> map = new HashMap<>();
            map.put("approval", approval);
            // 向人类反馈data中设置map
            state.withHumanFeedback(new OverAllState.HumanFeedback(map, ""));
            OverAllState overAllState = graph.call(state, config).get();
            Map<String, Object> data = overAllState.data();
            return R.success(data);
        } catch (Exception e) {
            log.error("error msg=[{}]", e.getMessage());
        }
        return R.success();
    }
}
