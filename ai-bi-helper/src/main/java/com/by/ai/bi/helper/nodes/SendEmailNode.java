package com.by.ai.bi.helper.nodes;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.by.ai.bi.helper.service.EmailService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.File;
import java.util.Map;
import java.util.Optional;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/7/15 22:13
 */
public class SendEmailNode implements NodeAction {


    private final EmailService emailService;

    public SendEmailNode(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * 业务逻辑
     * 1. 获取到excelFile
     * 2. 通过邮件发送器进行邮件发送
     *
     * @param state
     * @return
     * @throws Exception
     */
    @Override
    public Map<String, Object> apply(OverAllState state) throws Exception {
        // 1. 获取excelFile
        Optional<Object> excelFile = state.value("excelFile");
        // 2. 如果没有excelFile,则发送纯文本邮件
        if (excelFile.isEmpty()) {
            emailService.sendEmail("2423623805@qq.com", "查询数据不存在");
        } else {
            // 有excel文件则发送带附件的邮件
            emailService.sendEmailWithAttachment("2423623805@qq.com", (File) excelFile.get());
        }
        return Map.of();
    }
}
