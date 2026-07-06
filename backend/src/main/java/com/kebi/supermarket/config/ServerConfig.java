package com.kebi.supermarket.config;

import org.apache.catalina.connector.Connector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.servlet.server.ServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * 服务器配置类
 * 支持HTTP和HTTPS双端口访问
 */
@Configuration
public class ServerConfig {

    @Value("${server.http.port:8080}")
    private int httpPort;

    /**
     * 配置HTTP连接器（非安全端口）
     * 用于同时支持HTTP和HTTPS访问
     */
    @Bean
    public ServletWebServerFactory servletContainer() {
        TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory();
        
        // 添加HTTP连接器
        Connector httpConnector = new Connector("org.apache.coyote.http11.Http11NioProtocol");
        httpConnector.setPort(httpPort);
        httpConnector.setScheme("http");
        httpConnector.setSecure(false);
        // 将HTTP请求重定向到HTTPS（可选）
        // httpConnector.setRedirectPort(serverPort);
        
        tomcat.addAdditionalTomcatConnectors(httpConnector);
        return tomcat;
    }
}
