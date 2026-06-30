package com.ecom.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * 电商经营 AI 工具 - 后端启动类。
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class EcommerceAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceAiApplication.class, args);
    }
}
