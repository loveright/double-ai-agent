package com.by.ai.transfer.edges;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import com.alibaba.cloud.ai.graph.action.NodeAction;

import java.util.Map;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/10 21:41
 */
public class ApprovalEdge implements EdgeAction {


    /**
     * 业务逻辑
     * 1. 拿到人类审核节点生成的key的值，用来判断下一个节点应该是什么
     * @param state the agent state
     * @return
     * @throws Exception
     */
    @Override
    public String apply(OverAllState state) throws Exception {
        String humanApprovalNextStep = state.value("humanApprovalNextStep", "");
        if ("createInventoryTransferNode".equals(humanApprovalNextStep)) {
            return "createInventoryTransferNode";
        }
        return StateGraph.END;
    }
}
