package com.kebi.supermarket.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * 智谱GLM AI工具类
 * 
 * 功能说明：
 * - 替换原有的 DeepSeek 调用，使用智谱GLM大模型
 * - 提供 chat(String prompt) 方法，与原有接口保持一致
 * - 支持自定义模型、API地址、超时时间
 * 
 * 配置方式：
 * - 在 application.yml 中配置 zhipu.api-key、zhipu.url、zhipu.model
 * 
 * 技术栈：
 * - Java 8
 * - OkHttp3（HTTP客户端）
 * - fastjson（JSON解析）
 * 
 * @author Kebi System
 * @version 1.0
 */
@Component
public class ZhipuAiUtil {

    private static final Logger logger = LoggerFactory.getLogger(ZhipuAiUtil.class);

    // 智谱GLM配置
    @Value("${zhipu.api-key}")
    private String apiKey;

    @Value("${zhipu.model:glm-4-flash}")
    private String model;

    @Value("${zhipu.base-url:https://open.bigmodel.cn/api/paas/v4/chat/completions}")
    private String baseUrl;

    @Value("${zhipu.timeout:30000}")
    private int timeout;

    @Value("${zhipu.mock:false}")
    private boolean mockMode;

    // OkHttpClient 单例
    private static OkHttpClient httpClient;

    /**
     * 获取OkHttpClient实例
     * 配置超时时间和连接池
     */
    private OkHttpClient getHttpClient() {
        if (httpClient == null) {
            synchronized (ZhipuAiUtil.class) {
                if (httpClient == null) {
                    httpClient = new OkHttpClient.Builder()
                            .connectTimeout(timeout, TimeUnit.MILLISECONDS)
                            .readTimeout(timeout, TimeUnit.MILLISECONDS)
                            .writeTimeout(timeout, TimeUnit.MILLISECONDS)
                            .build();
                }
            }
        }
        return httpClient;
    }

    /**
     * 对话方法（核心方法）
     * 
     * 功能：
     * - 向智谱GLM发送对话请求
     * - 返回模型生成的回答文本
     * 
     * 与原有 DeepSeek.chat() 方法签名保持一致，业务代码无需修改
     *
     * @param prompt 用户输入的问题/提示词
     * @return 模型生成的回答文本
     * @throws ZhipuAiException API调用失败时抛出
     */
    public String chat(String prompt) throws ZhipuAiException {
        // Mock模式：返回模拟回答（用于开发测试）
        if (mockMode) {
            logger.info("智谱GLM Mock模式 - 返回模拟回答");
            return "你好！我是克比超市的智能助手。我可以帮助你了解超市的各项功能，包括：\n" +
                    "1. 商品管理 - 查看、添加、编辑商品信息\n" +
                    "2. 库存管理 - 实时监控库存状态\n" +
                    "3. 销售管理 - 查看销售订单和统计数据\n" +
                    "4. 会员管理 - 管理会员信息和积分\n" +
                    "5. 促销活动 - 创建和管理促销活动\n" +
                    "有什么需要帮助的吗？";
        }

        logger.info("智谱GLM对话请求 - 模型: {}, 问题: {}", model, 
                prompt.substring(0, Math.min(50, prompt.length())));

        try {
            // 1. 构造请求体（符合智谱OpenAI兼容格式）
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", model);

            // 2. 构造消息列表
            JSONObject message = new JSONObject();
            message.put("role", "user");
            message.put("content", prompt);

            requestBody.put("messages", new JSONObject[]{message});

            // 3. 构造HTTP请求
            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json; charset=utf-8"),
                    requestBody.toJSONString()
            );

            // 4. 构造Request（添加Authorization头）
            Request request = new Request.Builder()
                    .url(baseUrl)
                    .post(body)
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .build();

            // 5. 发送请求
            try (Response response = getHttpClient().newCall(request).execute()) {
                return handleResponse(response);
            }

        } catch (IOException e) {
            logger.error("智谱GLM API请求IO异常: {}", e.getMessage(), e);
            throw new ZhipuAiException("网络连接失败: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("智谱GLM API调用异常: {}", e.getMessage(), e);
            throw new ZhipuAiException("API调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 处理HTTP响应
     * 
     * 检查响应状态码，解析JSON返回体
     * 
     * @param response HTTP响应
     * @return 模型回答文本
     * @throws ZhipuAiException 处理失败时抛出
     */
    private String handleResponse(Response response) throws ZhipuAiException {
        try {
            // 1. 检查HTTP状态码
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "无响应体";
                logger.error("智谱GLM API返回错误状态码: {}, 响应: {}", 
                        response.code(), errorBody);
                throw new ZhipuAiException("API请求失败，HTTP状态码: " + response.code());
            }

            // 2. 解析响应体
            String responseBody = response.body().string();
            JSONObject jsonResponse = JSON.parseObject(responseBody);

            // 3. 检查业务错误码
            if (jsonResponse.containsKey("error")) {
                JSONObject error = jsonResponse.getJSONObject("error");
                String errorMessage = error.getString("message");
                logger.error("智谱GLM API业务错误: {}", errorMessage);
                throw new ZhipuAiException("API业务错误: " + errorMessage);
            }

            // 4. 提取回答内容
            if (jsonResponse.containsKey("choices")) {
                JSONObject choice = jsonResponse.getJSONArray("choices").getJSONObject(0);
                JSONObject message = choice.getJSONObject("message");
                String content = message.getString("content");

                logger.info("智谱GLM返回回答，长度: {}字符", content.length());
                return content.trim();
            } else {
                logger.error("智谱GLM响应格式异常，缺少choices字段: {}", responseBody);
                throw new ZhipuAiException("响应格式异常，缺少回答内容");
            }

        } catch (ZhipuAiException e) {
            throw e;
        } catch (Exception e) {
            logger.error("解析智谱GLM响应失败: {}", e.getMessage(), e);
            throw new ZhipuAiException("解析响应失败: " + e.getMessage(), e);
        }
    }

    /**
     * 智谱AI异常类
     * 
     * 用于封装所有AI调用相关的异常
     * 包括：网络异常、API错误、JSON解析错误等
     */
    public static class ZhipuAiException extends Exception {
        public ZhipuAiException(String message) {
            super(message);
        }

        public ZhipuAiException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
