package com.by.ai.bi.helper.service;

import java.io.File;

public interface EmailService {

    // 发送纯文本内容的邮件
    void sendEmail(String to, String content);

    // 发送带附件的邮件
    void sendEmailWithAttachment(String to, File file);
}
