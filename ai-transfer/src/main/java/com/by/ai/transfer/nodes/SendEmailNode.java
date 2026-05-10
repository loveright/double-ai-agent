package com.by.ai.transfer.nodes;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.by.ai.transfer.service.EmailService;

import java.util.Map;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/5/7 21:22
 */
public class SendEmailNode implements NodeAction {

    private final EmailService emailService;

    public SendEmailNode(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * 1. 拿到我们要发送的内容
     * 2. 发送邮件
     *       使用模板发送
     * @param state
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        String inventoryTransferJsonStr = state.value("inventoryTransferJsonStr", "");
        JSONObject jsonObject = JSONUtil.parseObj(inventoryTransferJsonStr);
        String comment = jsonObject.getStr("comment");
        String threadId = state.value("threadId", "");
        emailService.sendTemplateEmail("2423623805@qq.com",Map.of("inventoryTransferSaveParamStr",comment,
                                                                        "adoptLink","http://localhost:8876/saleProduct/approval?approval=true&threadId="+threadId,
                                                                        "rejectLink","http://localhost:8876/saleProduct/approval?approval=false&threadId="+threadId));
        return Map.of();
    }
}
