package com.by.ai.bi.helper.edges;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/7/18 14:15
 */
@Slf4j
public class EvaluateEdge implements EdgeAction {


    /**
     * 业务逻辑
     * 1. 拿到EvaluateNode生成的结果
     * 2. 拿到当前这个对话是第几次进行评估
     * 3. 返回下一个应该执行的节点
     * @param state
     * @return
     * @throws Exception
     */
    @Override
    public String apply(OverAllState state) throws Exception {
        // 1. 拿到EvaluateNode生成的结果
        String evaluateResult = state.value("evaluateResult", "");
        // 2. 拿到当前这个对话是第几次进行评估
        Integer loop = state.value("loop", 0);
        log.info("到达评估条件边，loop=[{}]", loop);
        // 3. 返回下一个应该执行的节点
        if (loop > 5) {
            return StateGraph.END;
        }
        if (!"PASS".equals(evaluateResult)) {
            return "GenSQLNode";
        }
        return "ExecSqlAndCreateExcelNode";
    }
}
