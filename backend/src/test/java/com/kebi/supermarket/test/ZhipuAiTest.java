package com.kebi.supermarket.test;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import okhttp3.*;

import java.util.concurrent.TimeUnit;

/**
 * 智谱GLM AI 测试类
 * 
 * 功能说明：
 * - 提供独立的 Main 方法，可直接运行测试
 * - 演示如何调用智谱GLM API
 * - 包含质谱数据分析示例
 * 
 * 使用方法：
 * 1. 设置 ZHIPU_API_KEY 环境变量或在代码中直接替换
 * 2. 运行 main 方法
 * 3. 查看控制台输出的分析结果
 * 
 * @author Kebi System
 * @version 1.0
 */
public class ZhipuAiTest {

    // 智谱GLM配置
    private static final String API_KEY = System.getenv("ZHIPU_API_KEY");
    private static final String BASE_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
    private static final String MODEL = "glm-4-flash";
    private static final int TIMEOUT = 30000;

    /**
     * 主测试方法
     * 
     * 演示如何调用智谱GLM进行对话
     */
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("智谱GLM AI 测试程序");
        System.out.println("========================================\n");

        // 检查API Key
        if (API_KEY == null || API_KEY.isEmpty() || API_KEY.equals("your-api-key-here")) {
            System.err.println("错误：请先设置 ZHIPU_API_KEY 环境变量");
            System.err.println("或在代码中替换 API_KEY 常量");
            return;
        }

        // 测试1：简单的问候
        System.out.println("【测试1】简单问候测试");
        System.out.println("-----------------------------------");
        testSimpleChat();
        System.out.println();

        // 测试2：质谱数据分析示例
        System.out.println("【测试2】质谱数据分析测试");
        System.out.println("-----------------------------------");
        testMassSpectrometryAnalysis();
        System.out.println();

        // 测试3：超市管理系统问题
        System.out.println("【测试3】超市管理系统问题测试");
        System.out.println("-----------------------------------");
        testSupermarketQuestion();
        System.out.println();

        System.out.println("========================================");
        System.out.println("测试完成！");
        System.out.println("========================================");
    }

    /**
     * 测试1：简单对话
     */
    private static void testSimpleChat() {
        try {
            String prompt = "你好，请介绍一下你自己";
            String response = chat(prompt);
            System.out.println("问题：" + prompt);
            System.out.println("回答：" + response);
        } catch (Exception e) {
            System.err.println("测试失败：" + e.getMessage());
        }
    }

    /**
     * 测试2：质谱数据分析
     * 
     * 模拟一个质谱数据分析场景
     */
    private static void testMassSpectrometryAnalysis() {
        try {
            String massSpecData = "质谱数据：\n" +
                    "m/z\t强度\n" +
                    "50.5\t120\n" +
                    "78.9\t350\n" +
                    "120.3\t890\n" +
                    "156.7\t1250\n" +
                    "203.4\t2100\n" +
                    "289.6\t1800\n" +
                    "355.8\t950\n" +
                    "412.3\t420\n";

            String prompt = "请分析以下质谱数据，推测可能的化合物类型和主要特征峰：\n" + massSpecData;

            String response = chat(prompt);
            System.out.println("问题：分析质谱数据");
            System.out.println("回答：");
            System.out.println(response);
        } catch (Exception e) {
            System.err.println("测试失败：" + e.getMessage());
        }
    }

    /**
     * 测试3：超市管理系统问题
     */
    private static void testSupermarketQuestion() {
        try {
            String prompt = "请介绍一下超市管理系统的会员管理功能，包括会员注册、积分规则、会员等级等";
            String response = chat(prompt);
            System.out.println("问题：" + prompt);
            System.out.println("回答：" + response);
        } catch (Exception e) {
            System.err.println("测试失败：" + e.getMessage());
        }
    }

    /**
     * 调用智谱GLM API
     * 
     * @param prompt 用户输入的提示词
     * @return 模型生成的回答
     * @throws Exception API调用失败时抛出
     */
    public static String chat(String prompt) throws Exception {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(TIMEOUT, TimeUnit.MILLISECONDS)
                .readTimeout(TIMEOUT, TimeUnit.MILLISECONDS)
                .writeTimeout(TIMEOUT, TimeUnit.MILLISECONDS)
                .build();

        // 构造请求体
        JSONObject requestBody = new JSONObject();
        requestBody.put("model", MODEL);

        JSONObject message = new JSONObject();
        message.put("role", "user");
        message.put("content", prompt);

        requestBody.put("messages", new JSONObject[]{message});

        // 构造Request
        RequestBody body = RequestBody.create(requestBody.toJSONString(), 
                MediaType.parse("application/json; charset=utf-8"));

        Request request = new Request.Builder()
                .url(BASE_URL)
                .post(body)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type", "application/json")
                .build();

        // 发送请求
        try (Response response = client.newCall(request).execute()) {
            return handleResponse(response);
        }
    }

    /**
     * 处理HTTP响应
     */
    private static String handleResponse(Response response) throws Exception {
        if (!response.isSuccessful()) {
            String errorBody = response.body() != null ? response.body().string() : "无响应体";
            throw new Exception("API请求失败，HTTP状态码: " + response.code() + "\n响应: " + errorBody);
        }

        String responseBody = response.body().string();
        JSONObject jsonResponse = JSON.parseObject(responseBody);

        if (jsonResponse.containsKey("error")) {
            JSONObject error = jsonResponse.getJSONObject("error");
            String errorMessage = error.getString("message");
            throw new Exception("API业务错误: " + errorMessage);
        }

        if (jsonResponse.containsKey("choices")) {
            JSONObject choice = jsonResponse.getJSONArray("choices").getJSONObject(0);
            JSONObject message = choice.getJSONObject("message");
            String content = message.getString("content");
            return content.trim();
        } else {
            throw new Exception("响应格式异常: " + responseBody);
        }
    }
}
