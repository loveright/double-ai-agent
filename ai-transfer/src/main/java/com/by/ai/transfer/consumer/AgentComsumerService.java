package com.by.ai.transfer.consumer;

import cn.hutool.core.util.IdUtil;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.by.ai.transfer.constants.TopicConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/14 22:15
 */
@Service
@Slf4j
public class AgentComsumerService {

    @Resource
    private CompiledGraph graph;

    @KafkaListener(topics = {TopicConstant.PRODUCT_SALE_TOPIC}, groupId = "group1")
    public void agentConsumer(List<String> messages, Acknowledgment acknowledgment) {
        try {
            log.info("batch size=[{}]",messages.size());
            messages.forEach(message->{
                log.info("receive message=[{}]", message);
                String threadId = IdUtil.simpleUUID();
                RunnableConfig config = RunnableConfig.builder().threadId(threadId).build();
                OverAllState overAllState = graph.call(Map.of("productId", message, "threadId", threadId), config).get();
                acknowledgment.acknowledge();
                log.info("cousumer end...");
            });
        } catch (Exception e) {
            log.error("consumer error msg=[{}]", e.getMessage());
            throw e;
        }
    }
}
