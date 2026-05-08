package com.by.ai.transfer.service;

import java.util.Map;

public interface EmailService {
    void sendTemplateEmail(String to, Map<String, Object> variables);
}
