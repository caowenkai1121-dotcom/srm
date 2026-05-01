package com.hjxh.srm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/**
 * WebSocket配置类
 *
 * @author hjxh
 * @date 2026
 */
@Configuration
public class WebSocketConfig {

    /**
     * 自动注册使用@ServerEndpoint注解声明的WebSocket端点
     */
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}
