package com.by.ai.transfer.config;

import com.alibaba.cloud.ai.graph.*;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.by.ai.transfer.edges.ApprovalEdge;
import com.by.ai.transfer.nodes.*;
import com.by.ai.transfer.service.EmailService;
import com.by.ai.transfer.service.InventoryOrderService;
import com.by.ai.transfer.service.SaleRecordService;
import com.by.ai.transfer.service.TransferOrderService;
import com.by.ai.transfer.service.base.BbInventoryService;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/4/23 20:51
 */
@Configuration
public class GraphConfig {

    @Resource
    private SaleRecordService saleRecordService;
    @Resource
    private BbInventoryService bbInventoryService;
    @Resource
    private InventoryOrderService inventoryOrderService;
    @Resource
    private EmailService emailService;
    @Resource
    private TransferOrderService transferOrderService;

    @Bean
    public CompiledGraph graph(ChatClient.Builder chatClientBuild) throws GraphStateException {

        KeyStrategyFactory keyStrategyFactory = new KeyStrategyFactory() {
            @Override
            public Map<String, KeyStrategy> apply() {
                return Map.of("productId", new ReplaceStrategy(),
                        "saleRecordData", new ReplaceStrategy(),
                        "nowProductInventoryData", new ReplaceStrategy(),
                        "inventoryOrderData", new ReplaceStrategy(),
                        "inventoryTransferStr",new ReplaceStrategy(),
                        "inventoryTransferJsonStr",new ReplaceStrategy(),
                        "humanApprovalNextStep",new ReplaceStrategy(),
                        "threadId",new ReplaceStrategy());
            }
        };
        StateGraph stateGraph = new StateGraph("inventoryTransferGraph", keyStrategyFactory);

        // 向图中添加节点
        stateGraph.addNode("saleRecordDataNode", AsyncNodeAction.node_async(new CollectSaleRecordNode(saleRecordService, bbInventoryService)));
        stateGraph.addNode("inventoryOrderDataNode", AsyncNodeAction.node_async(new CollectInventoryOrderNode(inventoryOrderService)));
        stateGraph.addNode("predictNode", AsyncNodeAction.node_async(new PredictNode(chatClientBuild.build())));
        stateGraph.addNode("extractNode", AsyncNodeAction.node_async(new ExtractNode(chatClientBuild.build())));
        stateGraph.addNode("sendEmailNode", AsyncNodeAction.node_async(new SendEmailNode(emailService)));
        stateGraph.addNode("humanApprovalNode", AsyncNodeAction.node_async(new HumanApprovalNode()));
        stateGraph.addNode("createInventoryTransferNode", AsyncNodeAction.node_async(new CreateInventoryTransferNode(transferOrderService)));

        // 往图中加边
        stateGraph.addEdge(StateGraph.START, "saleRecordDataNode");
        stateGraph.addEdge(StateGraph.START, "inventoryOrderDataNode");
        stateGraph.addEdge("saleRecordDataNode", "predictNode");
        stateGraph.addEdge("inventoryOrderDataNode", "predictNode");
        stateGraph.addEdge("predictNode", "extractNode");
        stateGraph.addEdge("extractNode","sendEmailNode");
        stateGraph.addEdge("sendEmailNode", "humanApprovalNode");
        stateGraph.addEdge("humanApprovalNode", "createInventoryTransferNode");
        stateGraph.addEdge("createInventoryTransferNode", StateGraph.END);
        stateGraph.addConditionalEdges("humanApprovalNode", AsyncEdgeAction.edge_async(new ApprovalEdge()), Map.of("createInventoryTransferNode","createInventoryTransferNode",
                                                                                                                            StateGraph.END,StateGraph.END));

        CompileConfig compileConfig = CompileConfig.builder().interruptBefore("humanApprovalNode").build();
        return stateGraph.compile(compileConfig);
    }
}
