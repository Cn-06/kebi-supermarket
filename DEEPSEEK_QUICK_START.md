# DeepSeek API 快速入门指南

## 🎯 已完成实现

### 后端代码
✅ `DeepSeekUtil.java` - DeepSeek API工具类
✅ `DeepSeekController.java` - REST API控制器
✅ `pom.xml` - 添加FastJSON2和HttpClient依赖
✅ `application.yml` - 添加DeepSeek配置

### 前端代码
✅ `src/api/deepseek.js` - 前端API调用封装
✅ `src/views/AIAssistant.vue` - AI智能助手页面

## 🚀 快速启动

### 步骤1：配置API密钥

编辑 `backend/src/main/resources/application.yml`：
```yaml
deepseek:
  api-key: sk-your-api-key-here  # 替换为你的DeepSeek API密钥
  model: deepseek-chat
  base-url: https://api.deepseek.com/v1
  timeout: 30000
```

获取API密钥：访问 https://platform.deepseek.com/

### 步骤2：启动后端服务

```bash
cd backend
mvn spring-boot:run
```

### 步骤3：测试接口

**健康检查：**
```bash
curl http://localhost:8787/api/deepseek/health
```

**发送问题：**
```bash
curl -X POST http://localhost:8787/api/deepseek/chat \
  -H "Content-Type: application/json" \
  -d '{"question": "你好"}'
```

**成功响应：**
```json
{
  "code": 200,
  "message": "success",
  "data": "你好！有什么可以帮助你的吗？"
}
```

## 🎨 前端集成

### 方式一：在路由中添加AI助手页面

编辑 `src/router/index.js`：
```javascript
{
  path: '/ai-assistant',
  name: 'AIAssistant',
  component: () => import('../views/AIAssistant.vue')
}
```

### 方式二：在现有页面中嵌入AI助手组件

在任意Vue组件中：
```vue
<template>
  <div>
    <h1>商城首页</h1>
    <AIAssistant /> <!-- 添加AI助手 -->
  </div>
</template>

<script setup>
import AIAssistant from './AIAssistant.vue'
</script>
```

## 📁 文件清单

```
backend/
├── src/main/java/com/kebi/supermarket/
│   ├── controller/
│   │   └── DeepSeekController.java      # API控制器
│   └── util/
│       └── DeepSeekUtil.java            # API工具类
├── src/main/resources/
│   └── application.yml                  # 配置文件
├── pom.xml                              # Maven依赖
└── DEEPSEEK_INTEGRATION_GUIDE.md       # 详细文档

frontend/src/
├── api/
│   └── deepseek.js                      # 前端API封装
└── views/
    └── AIAssistant.vue                  # AI助手页面
```

## ✨ 功能特性

### 后端特性
- ✅ 完整的异常处理（超时、网络异常、API错误）
- ✅ API密钥安全存储在后端，不暴露到前端
- ✅ 参数校验和长度限制
- ✅ 友好的错误提示信息
- ✅ 完善的日志记录
- ✅ 支持健康检查

### 前端特性
- ✅ 现代化UI设计
- ✅ 实时对话体验
- ✅ 加载动画
- ✅ 对话历史记录
- ✅ 自动滚动到底部
- ✅ 响应式布局
- ✅ 错误提示

## 🔧 自定义配置

### 修改超时时间
```yaml
deepseek:
  timeout: 60000  # 60秒超时
```

### 修改AI角色
在 `DeepSeekUtil.java` 的 `buildRequestBody` 方法中修改系统提示：
```java
systemMessage.put("content", "你是一个专业的助手...");
```

### 限制问题长度
在 `DeepSeekController.java` 的 `chat` 方法中修改：
```java
if (question.length() > 1000) {  // 改为 500 或其他值
```

## 📊 使用示例

### 1. Postman测试

1. 新建 POST 请求
2. URL: `http://localhost:8787/api/deepseek/chat`
3. Headers: `Content-Type: application/json`
4. Body:
```json
{
  "question": "请介绍一下超市系统的商品管理功能"
}
```

### 2. 前端调用示例

```javascript
// 发送问题
try {
  const res = await deepSeekApi.chat('超市系统有哪些功能？')
  console.log('AI回答:', res.data)
} catch (error) {
  console.error('请求失败:', error)
}

// 检查服务状态
const health = await deepSeekApi.health()
console.log('服务状态:', health.data)
```

## ⚠️ 注意事项

1. **API密钥安全**
   - 绝对不要将API密钥提交到Git仓库
   - 推荐使用环境变量配置
   - 生产环境务必设置合理的访问限制

2. **费用控制**
   - DeepSeek API按token计费
   - 建议添加用户调用频率限制
   - 监控API使用量

3. **错误处理**
   - 生产环境需要更完善的日志记录
   - 建议添加告警机制
   - 定期检查API额度

## 🐛 常见问题

**Q: 提示"连接超时"？**
A: 检查网络连接，或增大timeout配置值

**Q: 提示"Incorrect API key"？**
A: 检查API密钥是否正确，确保没有多余空格

**Q: 前端调用失败？**
A: 确保后端服务已启动，检查CORS配置

**Q: 如何查看日志？**
A: 后端控制台会输出DEBUG级别日志，包括请求和响应内容

## 📚 完整文档

详细的配置说明和常见问题解答，请查看：
- `backend/DEEPSEEK_INTEGRATION_GUIDE.md`
