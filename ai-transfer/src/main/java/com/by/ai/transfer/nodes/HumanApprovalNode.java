package com.by.ai.transfer.nodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.NodeAction;

import java.util.Map;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/10 14:03
 */
public class HumanApprovalNode implements NodeAction {

    /**
     * 业务逻辑
     * 1. 因为这个节点会阻塞，所以需要拿到人类反馈接口调用的时候传过来的参数
     * 2. 产生一个新的key,用于后面条件边做判断使用
     * @param state
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        Map<String, Object> data = state.humanFeedback().data();
        Boolean approval = (Boolean) data.getOrDefault("approval", false);
        String nextStep = StateGraph.END;
        if (approval) {
            nextStep = "createInventoryTransferNode";
        }
        return Map.of("humanApprovalNextStep",nextStep);
    }
}
