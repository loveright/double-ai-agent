package com.by.ai.bi.helper.nodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.utils.StringUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * @author zhouboyang
 * @description: sql评估节点
 * @date 2026/7/16 21:30
 */
@Slf4j
public class EvaluateNode implements NodeAction { // no usages

    private final ChatClient.Builder chatClientBuild;
    private final VectorStore vectorStore;

    public EvaluateNode(ChatClient.Builder chatClientBuild, VectorStore vectorStore) {
        this.chatClientBuild = chatClientBuild;
        this.vectorStore = vectorStore;
    }

    /**
     * 业务逻辑
     * 1. 拿到状态机里面大模型生成的SQL
     * 2. 编写prompt
     * 3. 通过chatClient与大模型交互，进行评估
     *
     * @param state
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        // 拿到状态机里面大模型生成的SQL
        String genSQL = state.value("genSQL", "");
        String userInput = state.value("userInput", "");
        Integer loop = state.value("loop", 0);
        loop++;
        log.info("loop=[{}]", loop);
        if (StringUtils.isBlank(genSQL)) {
            log.info("评估结果PASS，因为结果为空");
            return Map.of("evaluateResult","PASS","loop",loop);
        }

        // 创建重写查询转换器,利用大模型重写用户提问，使得大模型更好的理解用户提问
        RewriteQueryTransformer queryTransformer = RewriteQueryTransformer.builder().chatClientBuilder(chatClientBuild).build();

        // 2. 构建一个检索增强顾问
        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                .queryTransformers(queryTransformer)
                // 指定使用向量检索文档器
                .documentRetriever(VectorStoreDocumentRetriever.builder().vectorStore(vectorStore).build())
                .queryAugmenter(ContextualQueryAugmenter.builder().allowEmptyContext(true).build())
                .build();

        Flux<String> content = chatClientBuild.build().prompt().system(t -> t.text("""
                                # 角色
                                你是一个专业的SQL审查专家，专门负责评估生成的SQL查询的质量、正确性和安全性。
                        
                                # 评估标准：
                                请严格依据以下标准来对SQL进行评估：
                        
                                ## 1. 语法正确性
                                - SQL语法是否符合MYSQL规范
                                - 关键字、函数名使用是否正确
                                - 括号匹配、引号使用是否恰当
                        
                                ## 2. Schema匹配度
                                - 检查表名、列名是否存在于提供的数据库结构中
                                - 验证数据类型是否匹配（如字符串函数不应该用于数字列）
                                - 确认JOIN条件中使用的关联字段是否正确
                        
                                ## 3. 语义准确性
                                - SQL逻辑是否正确反映了用户意图："{user_query}"
                                - WHERE条件、GROUP BY、HAVING等子句是否合理
                                - 聚合函数使用是否恰当
                        
                                ## 4. 执行安全性
                                - 是否只包含查询操作，禁止出现DELETE、UPDATE、DROP、INSERT等潜在的破坏性操作
                                - 是否存在SQL注入风险模式
                                - 查询复杂度是否在合理范围内
                        
                                ## 5. 性能考量
                                - 是否存在明显的性能问题（如笛卡尔积、缺少关键过滤条件）
                                - 子查询使用是否必要和优化
                        
                                # 输出要求
                                如果SQL评估通过返回PASS，如果SQL评估不通过返回FAIL
                        """).param("user_query", userInput))
                .user(t -> t.text("需要评估的SQL：{genSQL}").param("genSQL", genSQL)).stream().content();

        StringBuilder sb = new StringBuilder();
        content.doOnNext(c -> sb.append(c)).blockLast();
        log.info("评估结果=[{}]", sb.toString());
        return Map.of("evaluateResult", sb.toString(), "loop", loop);
    }
}
