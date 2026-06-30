package com.ecom.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * AI 微服务（Python FastAPI）连接配置。
 */
@ConfigurationProperties(prefix = "ai.service")
public class AiServiceProperties {
    private String baseUrl = "http://localhost:8001";
    private int timeoutMs = 60000;

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public int getTimeoutMs() { return timeoutMs; }
    public void setTimeoutMs(int timeoutMs) { this.timeoutMs = timeoutMs; }
}
