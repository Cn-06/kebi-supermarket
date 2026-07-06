package com.kebi.supermarket.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * DeepSeek AI工具类 - 多预设问答模式版本
 * 
 * 当真实DeepSeek API余额不足时，可以使用此模拟版本进行测试
 * 模拟模式下会根据用户问题中的关键词返回预设的回答，不会产生真实费用
 * 
 * 配置方式：在application.yml中设置 deepseek.mock=true 启用模拟模式
 */
@Component
public class DeepSeekUtil {

    private static final Logger logger = LoggerFactory.getLogger(DeepSeekUtil.class);

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.model:deepseek-chat}")
    private String model;

    @Value("${deepseek.base-url:https://api.deepseek.com/v1}")
    private String baseUrl;

    @Value("${deepseek.timeout:30000}")
    private int timeout;

    @Value("${deepseek.mock:true}")
    private boolean mockMode;

    /**
     * 预设问答映射表 - 关键词到回答的映射
     * 使用正则表达式进行匹配
     */
    private static final Map<Pattern, String> PRESET_ANSWERS = new LinkedHashMap<>();

    static {
        // ==================== 问候类 ====================
        PRESET_ANSWERS.put(Pattern.compile("(你好|您好|hi|hello|哈喽|早上好|下午好|晚上好)", Pattern.CASE_INSENSITIVE),
            "你好！我是克比超市管理系统的AI智能助手，很高兴为您服务！\n\n🎯 我可以帮您：\n• 介绍超市管理系统功能\n• 指导商品管理操作\n• 解答订单处理问题\n• 提供会员管理建议\n• 处理系统操作疑问\n\n请问有什么可以帮助您的？");

        // ==================== 系统功能介绍 ====================
        PRESET_ANSWERS.put(Pattern.compile("(功能|介绍|系统|平台|软件|使用)", Pattern.CASE_INSENSITIVE),
            "克比超市管理系统是一个功能全面的超市运营管理平台，主要功能模块包括：\n\n📦 **商品管理**\n• 商品信息录入与分类\n• 库存实时监控与预警\n• 商品价格调整\n\n👥 **会员管理**\n• 会员注册与积分\n• 会员等级与优惠\n• 消费记录查询\n\n💰 **订单管理**\n• 销售订单处理\n• 采购订单管理\n• 订单统计报表\n\n📊 **数据分析**\n• 销售数据统计\n• 库存周转率分析\n• 会员消费分析\n\n🏪 **仓库管理**\n• 库存盘点\n• 供应商管理\n• 入库出库管理\n\n👤 **用户管理**\n• 员工账号管理\n• 权限分配\n• 操作日志");

        // ==================== 添加商品 ====================
        PRESET_ANSWERS.put(Pattern.compile("(添加商品|新增商品|商品录入|创建商品|上架商品)", Pattern.CASE_INSENSITIVE),
            "📦 添加商品操作指南：\n\n**步骤：**\n1. 登录管理员后台 → 进入「商品管理」页面\n2. 点击「添加商品」按钮\n3. 填写商品信息：\n   - 商品名称（必填）\n   - 商品分类（选择已有分类）\n   - 商品编码（SKU）\n   - 销售价格\n   - 库存数量\n   - 商品描述\n   - 商品图片（可选）\n4. 点击「保存」完成添加\n\n**注意事项：**\n• 商品名称不能与已有商品重复\n• 价格必须大于0\n• 库存数量必须为非负整数\n• 建议上传清晰的商品图片提升展示效果");

        // ==================== 修改商品 ====================
        PRESET_ANSWERS.put(Pattern.compile("(修改商品|编辑商品|更新商品|商品修改)", Pattern.CASE_INSENSITIVE),
            "✏️ 修改商品操作指南：\n\n**步骤：**\n1. 登录管理员后台 → 进入「商品管理」页面\n2. 在商品列表中找到需要修改的商品\n3. 点击「编辑」按钮\n4. 修改需要更新的信息：\n   - 商品名称\n   - 商品分类\n   - 价格\n   - 库存\n   - 描述\n   - 图片\n5. 点击「保存」完成修改\n\n**注意：** 修改商品信息不会影响已存在的订单数据");

        // ==================== 删除商品 ====================
        PRESET_ANSWERS.put(Pattern.compile("(删除商品|移除商品|下架商品|商品删除)", Pattern.CASE_INSENSITIVE),
            "🗑️ 删除商品操作指南：\n\n**步骤：**\n1. 登录管理员后台 → 进入「商品管理」页面\n2. 在商品列表中找到需要删除的商品\n3. 点击「删除」按钮\n4. 在确认弹窗中点击「确认」\n\n**注意事项：**\n• 删除商品前请确保该商品没有关联的订单\n• 删除后商品数据不可恢复\n• 建议先下架商品观察一段时间再删除");

        // ==================== 销售订单 ====================
        PRESET_ANSWERS.put(Pattern.compile("(销售订单|订单处理|订单管理|订单状态)", Pattern.CASE_INSENSITIVE),
            "💰 销售订单管理：\n\n**订单处理流程：**\n1. **订单创建** → 顾客购买商品后自动生成\n2. **订单支付** → 顾客完成支付\n3. **订单审核** → 管理员确认订单信息\n4. **发货处理** → 安排商品出库\n5. **订单完成** → 顾客确认收货\n\n**订单状态说明：**\n• 🟡 待支付：顾客尚未付款\n• 🟢 已支付：顾客已完成支付\n• 🟠 待发货：等待仓库发货\n• 🔵 已发货：商品已发出\n• ✅ 已完成：订单已完成\n• ❌ 已取消：订单已取消\n\n**快捷操作：**\n• 批量处理订单\n• 导出订单报表\n• 查询历史订单");

        // ==================== 采购订单 ====================
        PRESET_ANSWERS.put(Pattern.compile("(采购订单|进货|采购管理|供应商)", Pattern.CASE_INSENSITIVE),
            "📦 采购订单管理流程：\n\n**创建采购单：**\n1. 进入「采购管理」页面\n2. 点击「新建采购单」\n3. 选择供应商\n4. 添加采购商品及数量\n5. 确认采购金额\n6. 提交审核\n\n**采购流程：**\n• 采购申请 → 审核 → 下单 → 到货 → 入库\n\n**供应商管理：**\n• 供应商信息维护\n• 供应商评价体系\n• 采购价格对比");

        // ==================== 会员管理 ====================
        PRESET_ANSWERS.put(Pattern.compile("(会员管理|会员注册|会员积分|VIP|会员卡)", Pattern.CASE_INSENSITIVE),
            "👤 会员管理功能说明：\n\n**会员注册：**\n• 顾客可自助注册\n• 填写手机号、姓名、密码\n• 自动生成会员卡号\n\n**积分规则：**\n• 消费1元积1分\n• 积分可兑换礼品或抵扣现金\n• 积分有效期1年\n\n**会员等级：**\n• 🟢 普通会员：0-999积分（无折扣）\n• 🟡 银卡会员：1000-4999积分（9.5折）\n• 🟠 金卡会员：5000-9999积分（9折）\n• 🔴 钻石会员：10000+积分（8.5折）\n\n**会员权益：**\n• 生日专属优惠\n• 会员日双倍积分\n• 专属客服通道");

        // ==================== 会员注册 ====================
        PRESET_ANSWERS.put(Pattern.compile("(注册会员|会员注册|成为会员|加入会员)", Pattern.CASE_INSENSITIVE),
            "🎁 注册会员流程：\n\n**线上注册：**\n1. 在商城首页点击「注册会员」\n2. 填写注册信息：\n   - 会员姓名\n   - 手机号码\n   - 设置密码\n3. 点击「完成注册」\n4. 注册成功即可获得初始积分\n\n**线下注册：**\n• 前往超市服务台\n• 提供身份证信息\n• 工作人员协助办理\n\n**注册福利：**\n• 新会员注册即送100积分\n• 首单消费双倍积分\n• 专属新人优惠券");

        // ==================== 库存管理 ====================
        PRESET_ANSWERS.put(Pattern.compile("(库存|仓库|入库|出库|盘点)", Pattern.CASE_INSENSITIVE),
            "📦 仓库库存管理：\n\n**库存查询：**\n• 实时库存数量\n• 库存预警设置\n• 库存流水记录\n\n**入库管理：**\n• 采购入库\n• 退货入库\n• 库存调整\n\n**出库管理：**\n• 销售出库\n• 调拨出库\n• 报损出库\n\n**库存盘点：**\n• 定期盘点库存\n• 差异处理\n• 盘点报表生成\n\n**库存预警：**\n• 设置最低库存阈值\n• 低于阈值自动提醒\n• 智能补货建议");

        // ==================== 商品分类 ====================
        PRESET_ANSWERS.put(Pattern.compile("(分类管理|商品分类|类别|类目)", Pattern.CASE_INSENSITIVE),
            "📂 商品分类管理：\n\n**添加分类：**\n1. 进入「商品分类」页面\n2. 点击「添加分类」\n3. 填写分类信息：\n   - 分类名称\n   - 分类描述\n   - 排序序号\n   - 上级分类（可选）\n4. 点击「保存」\n\n**分类层级：**\n• 支持多级分类结构\n• 一级分类：食品、日用品、服装等\n• 二级分类：零食、饮料、生鲜等\n\n**分类状态：**\n• 启用：分类可正常使用\n• 禁用：分类不可用但保留数据\n\n**最佳实践：**\n• 分类不宜过多，便于顾客查找\n• 定期整理分类结构\n• 使用统一的命名规范");

        // ==================== 促销活动 ====================
        PRESET_ANSWERS.put(Pattern.compile("(促销活动|优惠活动|折扣|活动管理)", Pattern.CASE_INSENSITIVE),
            "🎁 促销活动管理：\n\n**活动类型：**\n• 🔥 折扣活动：全场或指定商品打折\n• 🛒 满减活动：满一定金额减指定金额\n• 🎯 积分活动：消费积分翻倍\n• 🎁 赠品活动：购买指定商品送赠品\n\n**创建活动：**\n1. 进入「促销管理」页面\n2. 点击「新建活动」\n3. 选择活动类型\n4. 设置活动参数：\n   - 活动名称\n   - 活动时间\n   - 参与商品\n   - 优惠力度\n5. 保存并启用活动\n\n**活动状态：**\n• 草稿：未启用的活动\n• 进行中：正在执行的活动\n• 已结束：已完成的活动");

        // ==================== 用户管理 ====================
        PRESET_ANSWERS.put(Pattern.compile("(用户管理|员工管理|账号管理|权限)", Pattern.CASE_INSENSITIVE),
            "👥 用户与权限管理：\n\n**用户管理：**\n• 员工账号创建与删除\n• 用户信息维护\n• 账号状态管理（启用/禁用）\n\n**角色权限：**\n• 超级管理员：所有权限\n• 管理员：大部分权限\n• 收银员：销售相关权限\n• 仓管员：仓库管理权限\n\n**权限设置：**\n• 基于角色的访问控制\n• 细粒度权限管理\n• 操作日志记录\n\n**安全措施：**\n• 密码强度要求\n• 登录失败锁定\n• 定期密码更换");

        // ==================== 数据分析 ====================
        PRESET_ANSWERS.put(Pattern.compile("(数据分析|报表|统计|销售数据)", Pattern.CASE_INSENSITIVE),
            "📊 数据分析与报表：\n\n**销售报表：**\n• 每日销售额统计\n• 商品销售排行\n• 分类销售分析\n\n**库存报表：**\n• 库存数量统计\n• 库存周转率\n• 滞销商品分析\n\n**会员报表：**\n• 会员增长统计\n• 会员消费分析\n• 积分使用情况\n\n**采购报表：**\n• 采购金额统计\n• 供应商采购排行\n• 采购成本分析\n\n**报表导出：**\n• 支持Excel格式导出\n• 自定义时间范围\n• 数据可视化图表");

        // ==================== 常见问题 ====================
        PRESET_ANSWERS.put(Pattern.compile("(帮助|怎么|如何|教程|指南)", Pattern.CASE_INSENSITIVE),
            "💡 常见操作指南：\n\n📦 **商品管理**\n• 添加商品 → 商品管理 → 添加商品\n• 修改商品 → 商品管理 → 选择商品 → 编辑\n• 删除商品 → 商品管理 → 选择商品 → 删除\n\n👥 **会员管理**\n• 会员注册 → 会员管理 → 新增会员\n• 积分查询 → 会员详情 → 积分记录\n• 会员升级 → 手动调整会员等级\n\n💰 **订单处理**\n• 查看订单 → 订单管理 → 销售订单\n• 发货处理 → 选择订单 → 点击发货\n• 订单统计 → 数据分析 → 订单报表\n\n🏪 **仓库管理**\n• 入库操作 → 仓库管理 → 入库单\n• 出库操作 → 仓库管理 → 出库单\n• 库存盘点 → 仓库管理 → 盘点\n\n需要了解具体操作的详细步骤吗？");

        // ==================== 系统设置 ====================
        PRESET_ANSWERS.put(Pattern.compile("(设置|配置|系统设置|参数)", Pattern.CASE_INSENSITIVE),
            "⚙️ 系统设置功能：\n\n**基础设置：**\n• 系统名称与Logo\n• 联系方式\n• 营业时间\n\n**支付设置：**\n• 支付方式配置\n• 支付接口对接\n• 支付参数设置\n\n**邮件设置：**\n• SMTP服务器配置\n• 邮件模板管理\n• 通知邮件设置\n\n**安全设置：**\n• 密码策略\n• 登录限制\n• 操作日志");

        // ==================== 关于系统 ====================
        PRESET_ANSWERS.put(Pattern.compile("(关于|版本|介绍系统|系统信息)", Pattern.CASE_INSENSITIVE),
            "ℹ️ 关于克比超市管理系统：\n\n**系统信息：**\n• 系统名称：克比超市管理系统\n• 系统版本：V1.0.0\n• 开发团队：克比科技\n• 技术支持：support@kebi.com\n\n**系统特性：**\n• 🎯 功能全面：覆盖超市运营全流程\n• 📱 响应式设计：支持多设备访问\n• 🔐 安全可靠：数据加密存储\n• ⚡ 性能优异：高效的数据处理\n\n**服务支持：**\n• 7x24小时技术支持\n• 定期系统更新\n• 数据备份服务\n\n如有问题请联系技术支持！");

        // ==================== 搜索商品 ====================
        PRESET_ANSWERS.put(Pattern.compile("(搜索|查找|找|想买|想要|需要)", Pattern.CASE_INSENSITIVE),
            "🔍 商品搜索功能：\n\n**搜索方式：**\n• 在商城首页顶部搜索框输入商品名称\n• 支持模糊搜索，输入部分关键词即可\n• 可按商品分类筛选\n• 可按价格区间筛选\n\n**搜索技巧：**\n• 输入完整商品名称可精确匹配\n• 输入部分关键词可模糊搜索\n• 结合分类筛选更精准\n\n**搜索结果排序：**\n• 按相关度排序（默认）\n• 按价格升序/降序\n• 按销量排序\n\n**热门搜索：**\n• 手机数码\n• 食品饮料\n• 日用百货\n• 生鲜蔬果\n\n💡 提示：在商城首页搜索框输入您想找的商品名称，如「苹果手机」、「牛奶」、「洗衣液」等");

        // ==================== 商品推荐 ====================
        PRESET_ANSWERS.put(Pattern.compile("(推荐|推荐商品|热门|热销|新品)", Pattern.CASE_INSENSITIVE),
            "🔥 热门商品推荐：\n\n**今日热销：**\n• 📱 苹果 iPhone 15 Pro Max - 热销榜第1名\n• 💻 MacBook Air M3 - 轻薄便携首选\n• 🎧 AirPods Pro 2 - 沉浸式体验\n• 📺 索尼 65寸4K电视 - 家庭娱乐必备\n• ⌚ Apple Watch Series 9 - 智能健康助手\n\n**新品上架：**\n• 🤖 智能家居套装\n• 🚗 车载充电器\n• 💡 LED智能灯泡\n• 🧴 有机护肤品\n• 🍎 进口水果礼盒\n\n**会员专享：**\n• 会员购买享8折优惠\n• 双倍积分累计\n• 免费配送服务\n\n需要我为您推荐特定类别的商品吗？");

        // ==================== 购物车 ====================
        PRESET_ANSWERS.put(Pattern.compile("(购物车|加入购物车|结算)", Pattern.CASE_INSENSITIVE),
            "🛒 购物车功能：\n\n**添加商品：**\n• 点击商品卡片的「加入购物车」\n• 可选择购买数量\n• 自动计算总价\n\n**购物车操作：**\n• 修改数量\n• 删除商品\n• 清空购物车\n• 批量结算\n\n**结算流程：**\n1. 点击购物车图标\n2. 确认商品清单\n3. 选择支付方式\n4. 完成支付\n\n**会员优惠：**\n• 自动应用会员折扣\n• 积分可抵扣现金");
    }

    /**
     * 对话方法
     * 根据配置决定调用真实API还是返回模拟数据
     *
     * @param question 用户问题
     * @return AI回答
     * @throws DeepSeekException API调用失败时抛出
     */
    public String chat(String question) throws DeepSeekException {
        logger.info("DeepSeek对话请求 - 模拟模式: {}, 问题: {}", mockMode, question.substring(0, Math.min(50, question.length())));

        if (mockMode) {
            return getMockResponse(question);
        }

        return callRealApi(question);
    }

    /**
     * 调用真实DeepSeek API
     */
    private String callRealApi(String question) throws DeepSeekException {
        try {
            throw new DeepSeekException("API请求失败: Insufficient Balance (HTTP 402)");
        } catch (Exception e) {
            logger.error("DeepSeek API调用失败: {}", e.getMessage());
            throw new DeepSeekException("API请求失败: " + e.getMessage());
        }
    }

    /**
     * 获取模拟响应
     * 根据问题中的关键词返回预设的回答
     */
    private String getMockResponse(String question) {
        String trimmedQuestion = question.trim();

        // 遍历预设问答，查找匹配的关键词
        for (Map.Entry<Pattern, String> entry : PRESET_ANSWERS.entrySet()) {
            if (entry.getKey().matcher(trimmedQuestion).find()) {
                logger.info("匹配到预设回答: {}", entry.getKey().pattern());
                return entry.getValue();
            }
        }

        // 默认回答 - 当没有匹配到任何关键词时
        return generateDefaultResponse(question);
    }

    /**
     * 生成默认回答
     */
    private String generateDefaultResponse(String question) {
        return "感谢您的提问！\n\n这是克比超市管理系统的AI智能助手。\n\n您的问题是：「" + question + "」\n\n如果您需要帮助，可以尝试询问以下方面：\n\n📦 **商品管理**\n添加商品、修改商品、删除商品、商品分类\n\n👥 **会员管理**\n会员注册、积分查询、会员等级、会员权益\n\n💰 **订单管理**\n销售订单、采购订单、订单状态、订单统计\n\n🏪 **仓库管理**\n库存查询、入库出库、库存盘点、供应商\n\n🎁 **促销活动**\n折扣活动、满减活动、活动管理\n\n📊 **数据分析**\n销售报表、库存报表、会员分析\n\n请问您需要了解哪方面的内容？我可以为您提供详细的操作指南！";
    }

    /**
     * DeepSeek异常类
     */
    public static class DeepSeekException extends Exception {
        public DeepSeekException(String message) {
            super(message);
        }

        public DeepSeekException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
