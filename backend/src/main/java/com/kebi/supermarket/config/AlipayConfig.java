package com.kebi.supermarket.config;

import com.alipay.easysdk.factory.Factory;
import com.alipay.easysdk.kernel.Config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

@Slf4j
@Configuration
public class AlipayConfig {

    @Value("${alipay.app-id:}")
    private String appId;

    @Value("${alipay.private-key:}")
    private String privateKey;

    @Value("${alipay.alipay-public-key:}")
    private String alipayPublicKey;

    @Value("${alipay.gateway:openapi.alipaydev.com}")
    private String gateway;

    @Value("${alipay.sandbox:false}")
    private boolean sandbox;

    @PostConstruct
    public void init() {
        if (appId == null || appId.isEmpty() || privateKey == null || privateKey.isEmpty()) {
            log.warn("支付宝配置缺失，将使用模拟支付模式。请配置 alipay.app-id, alipay.private-key, alipay.alipay-public-key");
            return;
        }

        try {
            Config config = new Config();
            config.protocol = "https";
            config.gatewayHost = gateway;
            config.signType = "RSA2";
            config.appId = appId;
            config.merchantPrivateKey = privateKey;
            config.alipayPublicKey = alipayPublicKey;

            if (sandbox) {
                config.signType = "RSA2";
            }

            Factory.setOptions(config);
            log.info("支付宝SDK初始化成功，使用沙箱环境: {}", sandbox);
        } catch (Exception e) {
            log.error("支付宝SDK初始化失败: {}", e.getMessage());
        }
    }

    public boolean isConfigured() {
        return appId != null && !appId.isEmpty() && privateKey != null && !privateKey.isEmpty();
    }
}
