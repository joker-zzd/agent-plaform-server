package com.agent.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Agent 平台的 Spring Boot 启动入口。
 */
@SpringBootApplication
public class AgentPlatformApplication {

    /**
     * 启动平台并加载当前环境的应用配置。
     *
     * @param args 应用启动参数
     */
    public static void main(String[] args) {
        SpringApplication.run(AgentPlatformApplication.class, args);
    }
}
