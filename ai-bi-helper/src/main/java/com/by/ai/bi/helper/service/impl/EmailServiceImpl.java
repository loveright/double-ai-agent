package com.by.ai.bi.helper.service.impl;

import com.by.ai.bi.helper.service.EmailService;
import jakarta.annotation.Resource;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.File;

/**
 * @author zhouboyang
 * @description:
 * @date 2026/7/15 22:12
 */
@Slf4j
@Service
public class EmailServiceImpl implements EmailService {


    @Resource
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;

    @Override
    public void sendEmail(String to, String content) {

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(message, true, "UTF-8");
            mimeMessageHelper.setTo(to);
            mimeMessageHelper.setText(content);
            mimeMessageHelper.setSubject("AI生成报表");
            mimeMessageHelper.setFrom(from);
            mailSender.send(message);
            log.info("Email send success");
        } catch (MessagingException e) {
            log.error("Email send error,error msg=[{}]",e.getMessage());
            throw new RuntimeException(e.getMessage());
        }

    }

    @Override
    public void sendEmailWithAttachment(String to, File file) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(message, true, "UTF-8");
            mimeMessageHelper.setFrom(from);
            mimeMessageHelper.setTo(to);
            mimeMessageHelper.setText("附件中的内容由AI报表助手生成，请查收！！！");
            mimeMessageHelper.setSubject("AI生成报表");
            // 填充文件
            FileSystemResource fileSystemResource = new FileSystemResource(file);
            // 添加附件
            mimeMessageHelper.addAttachment(file.getName(),fileSystemResource);
            mailSender.send(message);
            log.info("Email send success");
        } catch (MessagingException e) {
            log.error("Email send error,error msg=[{}]",e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }
}
