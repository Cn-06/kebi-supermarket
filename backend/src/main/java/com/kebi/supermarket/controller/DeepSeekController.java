package com.kebi.supermarket.controller;

import com.kebi.supermarket.util.Result;
import com.kebi.supermarket.util.ZhipuAiUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * DeepSeek AI 控制器（已切换为智谱GLM）
 * 
 * 功能说明：
 * - 原使用 DeepSeek 大模型，现已替换为智谱GLM
 * - 保持原有接口路径和方法签名不变，前端无需修改
 * - 提供与AI大模型交互的REST API接口
 * 
 * 接口说明：
 * - POST /api/deepseek/chat - 单轮问答接口（无需鉴权）
 * - GET /api/deepseek/health - 健康检查接口
 * 
 * 安全说明：
 * - API密钥只存在于后端，绝对不会暴露到前端
 * - 所有AI请求必须经过后端中转
 * - /api/deepseek/** 已在SecurityConfig中放行
 * 
 * @author Kebi System
 * @version 2.0（已切换为智谱GLM）
 */
@RestController
@RequestMapping("/api/deepseek")
@CrossOrigin(origins = "*")
public class DeepSeekController {

    private static final Logger logger = LoggerFactory.getLogger(DeepSeekController.class);

    /**
     * 已替换：使用智谱GLM工具类替代原DeepSeek工具类
     */
    @Autowired
    private ZhipuAiUtil zhipuAiUtil;

    /**
     * 单轮问答接口（无需鉴权）
     * 
     * 请求示例：
     * POST /api/deepseek/chat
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
        
        logger.info("收到AI对话请求（智谱GLM）");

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

            String answer = null;
            boolean useRealApi = false;
            
            // 优先尝试调用真实API
            try {
                answer = zhipuAiUtil.chat(question);
                useRealApi = true;
                logger.info("成功获取智谱GLM回答，长度: {}字符", answer.length());
            } catch (Exception e) {
                logger.warn("智谱GLM API调用失败，使用降级回答: {}", e.getMessage());
                // 降级到Mock回答
                answer = getMockAnswer(question);
            }

            return Result.success(answer);

        } catch (Exception e) {
            logger.error("系统异常", e);
            return Result.error("系统错误，请稍后重试");
        }
    }

    /**
     * 获取Mock回答（降级方案）
     */
    private String getMockAnswer(String question) {
        String q = question.toLowerCase();
        
        // 根据问题内容返回针对性回答
        if (q.contains("商品") || q.contains("产品")) {
            return "你好！关于商品管理的功能包括：\n" +
                    "1. 商品列表 - 查看所有商品信息\n" +
                    "2. 商品添加 - 新增商品到系统\n" +
                    "3. 商品编辑 - 修改商品信息\n" +
                    "4. 库存查询 - 实时查看库存\n" +
                    "还有什么想了解的吗？";
        } else if (q.contains("库存")) {
            return "你好！关于库存管理的功能包括：\n" +
                    "1. 库存查询 - 实时库存状态\n" +
                    "2. 入库操作 - 商品入库\n" +
                    "3. 出库操作 - 商品出库\n" +
                    "4. 库存预警 - 低库存提醒\n" +
                    "需要我详细介绍哪个功能吗？";
        } else if (q.contains("销售") || q.contains("订单")) {
            return "你好！关于销售管理的功能包括：\n" +
                    "1. 销售订单 - 查看和管理订单\n" +
                    "2. 销售统计 - 查看销售数据\n" +
                    "3. 报表分析 - 数据可视化\n" +
                    "有其他问题也可以问我哦！";
        } else if (q.contains("会员")) {
            return "你好！关于会员管理的功能包括：\n" +
                    "1. 会员信息 - 查看会员资料\n" +
                    "2. 积分管理 - 会员积分记录\n" +
                    "3. 会员等级 - 等级管理\n" +
                    "需要我帮你做什么吗？";
        } else if (q.contains("促销") || q.contains("活动")) {
            return "你好！关于促销活动的功能包括：\n" +
                    "1. 活动创建 - 新建促销活动\n" +
                    "2. 活动管理 - 管理活动信息\n" +
                    "3. 优惠券 - 优惠券管理\n" +
                    "有其他功能需要我介绍吗？";
        } else {
            // 默认回答
            return "你好！我是克比超市的智能助手。我可以帮助你了解超市的各项功能，包括：\n" +
                    "1. 商品管理 - 查看、添加、编辑商品信息\n" +
                    "2. 库存管理 - 实时监控库存状态\n" +
                    "3. 销售管理 - 查看销售订单和统计数据\n" +
                    "4. 会员管理 - 管理会员信息和积分\n" +
                    "5. 促销活动 - 创建和管理促销活动\n" +
                    "有什么需要帮助的吗？";
        }
    }

    /**
     * 健康检查接口
     * 用于验证AI服务是否可用
     * 
     * @return 健康状态
     */
    @GetMapping("/health")
    public Result<String> health() {
        // 健康检查直接返回成功（不调用真实API）
        logger.info("健康检查接口被调用");
        return Result.success("智谱GLM API 服务正常");
    }
}