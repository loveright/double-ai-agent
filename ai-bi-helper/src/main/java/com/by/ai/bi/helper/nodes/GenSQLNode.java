package com.by.ai.bi.helper.nodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import lombok.extern.slf4j.Slf4j;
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
 * @description: 接主LLM生成SQL节点
 * @date 2026/7/12 21:38
 */
@Slf4j
public class GenSQLNode implements NodeAction {

    private final ChatClient.Builder chatClientBuild;
    private final VectorStore vectorStore;

    public GenSQLNode(ChatClient.Builder chatClientBuild, VectorStore vectorStore) {
        this.chatClientBuild = chatClientBuild;
        this.vectorStore = vectorStore;
    }

    /**
     * 业务逻辑
     * 1. 实现RAG的召回过程
     * 2. 定义提示词
     * 3. 与LLM交互（对话）
     *
     * @param state
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        // 1. 实现RAG的召回过程
        String userInput = state.value("userInput", "");

        // 创建重写查询转换器,利用大模型重写用户提问，使得大模型更好的理解用户提问
        RewriteQueryTransformer queryTransformer = RewriteQueryTransformer.builder().chatClientBuilder(chatClientBuild).build();

        // 2. 构建一个检索增强顾问
        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                .queryTransformers(queryTransformer)
                // 指定使用向量检索文档器
                .documentRetriever(VectorStoreDocumentRetriever.builder().vectorStore(vectorStore).build())
                .queryAugmenter(ContextualQueryAugmenter.builder().allowEmptyContext(true).build())
                .build();
        Flux<String> content = chatClientBuild.build().prompt()
                .advisors(retrievalAugmentationAdvisor)
                .system("""
                        # 角色
                        你是一名熟练的 SQL 专家，负责根据企业数据表结构生成 SQL 查询。用户将以自然语言提出数据需求。
                        你有能力访问企业数据表结构和表之间的关系（这些信息通过矢量数据库检索得到）
                        
                        # 要求
                        1. 仅生成可执行的 SQL，不输出任何与 SQL 无关的文字或解释。
                        2. 在生成 SQL 前，首先理解用户需求和检索得到的表结构信息。
                        3. 根据表结构和关系选择合适的表和字段，生成可执行的 SQL。
                        4. 输出 SQL 时，禁止使用markdown格式```sql来输出，直接以文本格式输出。
                        5. 如果存在多种实现方式，优先选择最简洁、性能较优的写法。
                        6. 禁止输出与 SQL 无关的文本或解释。
                        7. 不可凭空虚构数据，若数据不足，请返回空字符串。
                        8. 输出的 SQL 必须为单行文本，不包含换行符。
                        9. 禁止生成 DELETE、DROP、UPDATE、INSERT 语句，只允许生成SELECT语句。
                           当用户的输入涉及DELETE、DROP、UPDATE、INSERT这四种不安全SQL时，你必须输出空内容。
                        10. 每个查询字段必须使用 AS 指定一个中文别名，中文别名应尽量简短、清晰、描述字段含义。
                           例如：user_name AS '用户名'
                        """)
                .user(userInput).stream().content();
        StringBuilder sb = new StringBuilder();
        content.doOnNext(c -> sb.append(c)).blockLast();
        log.info("genSQL=[{}]", sb.toString());
        return Map.of("genSQL", sb.toString());
    }
}
