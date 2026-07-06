package com.kebi.supermarket.controller;

import com.kebi.supermarket.util.ZhipuAiUtil;
import com.kebi.supermarket.util.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 智谱GLM AI控制器
 * 
 * 功能说明：
 * - 提供与智谱GLM大模型交互的REST API接口
 * - 完全替换原有的 DeepSeek 控制器
 * - 保持原有接口路径、方法名、参数、返回结构不变
 * 
 * 接口说明：
 * - POST /api/zhipu/chat - 单轮问答接口（无需鉴权）
 * - GET /api/zhipu/health - 健康检查接口
 * 
 * 安全说明：
 * - API密钥只存在于后端，绝对不会暴露到前端
 * - 所有AI请求必须经过后端中转
 * - /api/zhipu/** 已在SecurityConfig中放行
 * 
 * @author Kebi System
 * @version 1.0
 */
@RestController
@RequestMapping("/api/zhipu")
@CrossOrigin(origins = "*")
public class ZhipuController {

    private static final Logger logger = LoggerFactory.getLogger(ZhipuController.class);

    @Autowired
    private ZhipuAiUtil zhipuAiUtil;

    /**
     * 单轮问答接口（无需鉴权）
     * 
     * 请求示例：
     * POST /api/zhipu/chat
     * Content-Type: application/json
     * 
     * {
     *   "question": "你好，请介绍一下超市管理系统有哪些功能？"
     * }
     * 
     * 响应示例：
     * {
     *   "code": 200,
     *   "message": "success",
     *   "data": "超市管理系统主要包括以下功能..."
     * }
     * 
     * @param request 请求体，包含问题内容
     * @return 统一格式的响应
     */
    @PostMapping("/chat")
    public Result<String> chat(@RequestBody Map<String, String> request) {
        
        logger.info("收到智谱GLM对话请求");

        try {
            String question = request.get("question");
            if (question == null || question.trim().isEmpty()) {
                logger.warn("收到空问题请求");
                return Result.error("问题内容不能为空");
            }

            if (question.length() > 1000) {
                logger.warn("问题内容过长: {}字符", question.length());
                return Result.error("问题内容过长，请控制在1000字以内");
            }

            logger.info("正在处理问题: {}", question.substring(0, Math.min(50, question.length())));

            // 调用智谱GLM（与原有DeepSeek.chat()方法签名一致）
            String answer = zhipuAiUtil.chat(question);

            logger.info("成功获取AI回答，长度: {}字符", answer.length());

            return Result.success(answer);

        } catch (ZhipuAiUtil.ZhipuAiException e) {
            logger.error("智谱GLM API调用失败: {}", e.getMessage());
            return Result.error(e.getMessage());

        } catch (Exception e) {
            logger.error("系统异常", e);
            return Result.error("系统错误，请稍后重试");
        }
    }

    /**
     * 健康检查接口
     * 用于验证智谱GLM服务是否可用
     * 
     * @return 健康状态
     */
    @GetMapping("/health")
    public Result<String> health() {
        try {
            String testQuestion = "你好";
            String answer = zhipuAiUtil.chat(testQuestion);
            
            if (answer != null && !answer.isEmpty()) {
                return Result.success("智谱GLM API 服务正常");
            } else {
                return Result.error("智谱GLM API 返回异常");
            }
        } catch (Exception e) {
            logger.error("智谱GLM健康检查失败", e);
            return Result.error("智谱GLM API 服务不可用: " + e.getMessage());
        }
    }
}
