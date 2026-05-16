package com.by.ai.transfer.consumer;

import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.by.ai.transfer.constants.KeyPrefixConstant;
import com.by.ai.transfer.constants.TopicConstant;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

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

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @KafkaListener(topics = {TopicConstant.PRODUCT_SALE_TOPIC}, groupId = "group1")
    public void agentConsumer(List<String> messages, Acknowledgment acknowledgment) {
        try {
            log.info("batch size=[{}]", messages.size());
            messages.forEach(message -> {
                log.info("receive message=[{}]", message);
                // 幂等判断
                JSONObject jsonObject = JSONUtil.parseObj(message);
                Integer productId = jsonObject.getInt("productId");
                Integer warehouseId = jsonObject.getInt("warehouseId");
                String saleDate = jsonObject.getStr("saleDate");
                // 拼redis的唯一key
                String key = KeyPrefixConstant.PRODUCT_SALE_ONLY_KEY + productId + ":" + warehouseId + ":" + saleDate;
                Boolean result = stringRedisTemplate.opsForValue().setIfAbsent(key, message, 1l, TimeUnit.DAYS);
                if (!result) {
                    acknowledgment.acknowledge();
                    return;
                }
                // 触发Agent执行
                String threadId = IdUtil.simpleUUID();
                RunnableConfig config = RunnableConfig.builder().threadId(threadId).build();
                OverAllState overAllState = graph.call(Map.of("productId", String.valueOf(productId), "threadId", threadId), config).get();
                acknowledgment.acknowledge();
                log.info("cousumer end...");
            });
        } catch (Exception e) {
            log.error("consumer error msg=[{}]", e.getMessage());
            throw e;
        }
    }
}
