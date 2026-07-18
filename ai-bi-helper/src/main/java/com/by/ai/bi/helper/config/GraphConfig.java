package com.by.ai.bi.helper.config;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.KeyStrategy;
import com.alibaba.cloud.ai.graph.KeyStrategyFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncCommandAction;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.by.ai.bi.helper.edges.EvaluateEdge;
import com.by.ai.bi.helper.nodes.EvaluateNode;
import com.by.ai.bi.helper.nodes.ExecSqlAndCreateExcelNode;
import com.by.ai.bi.helper.nodes.GenSQLNode;
import com.by.ai.bi.helper.nodes.SendEmailNode;
import com.by.ai.bi.helper.service.EmailService;
import com.by.ai.common.domain.vo.R;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/7/12 21:32
 */
@Configuration
public class GraphConfig {

    @Resource
    private VectorStore vectorStore;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Resource
    private EmailService emailService;

    @Bean
    public CompiledGraph graph(ChatClient.Builder chatClientBuilder) throws GraphStateException {

        KeyStrategyFactory keyStrategyFactory = new KeyStrategyFactory() {
            @Override
            public Map<String, KeyStrategy> apply() {
                return Map.of("userInput", new ReplaceStrategy(),
                        "genSQL", new ReplaceStrategy(),
                        "excelFile", new ReplaceStrategy(),
                        "evaluateResult", new ReplaceStrategy(),
                        "loop",new ReplaceStrategy());
            }
        };
        StateGraph stateGraph = new StateGraph("biHelperGraph", keyStrategyFactory);

        // 添加节点
        stateGraph.addNode("GenSQLNode", AsyncNodeAction.node_async(new GenSQLNode(chatClientBuilder, vectorStore)));
        stateGraph.addNode("ExecSqlAndCreateExcelNode", AsyncNodeAction.node_async(new ExecSqlAndCreateExcelNode(jdbcTemplate)));
        stateGraph.addNode("SendEmailNode", AsyncNodeAction.node_async(new SendEmailNode(emailService)));
        stateGraph.addNode("EvaluateNode", AsyncNodeAction.node_async(new EvaluateNode(chatClientBuilder,vectorStore)));

        // 添加边
        stateGraph.addEdge(StateGraph.START, "GenSQLNode");
        stateGraph.addEdge("GenSQLNode", "EvaluateNode");
        stateGraph.addConditionalEdges("EvaluateNode", AsyncEdgeAction.edge_async(new EvaluateEdge()), Map.of("GenSQLNode", "GenSQLNode",
                "ExecSqlAndCreateExcelNode", "ExecSqlAndCreateExcelNode", StateGraph.END, StateGraph.END));
        stateGraph.addEdge("ExecSqlAndCreateExcelNode", "SendEmailNode");
        stateGraph.addEdge("SendEmailNode", StateGraph.END);

        return stateGraph.compile();
    }
}
