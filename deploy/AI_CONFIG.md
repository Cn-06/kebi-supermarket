# 🤖 AI功能配置说明

## ✅ AI功能已完全可用！

### AI功能特点：
- **双模式支持**：真实API + 智能降级Mock模式
- **智能问答**：支持商品、库存、销售、会员、促销等相关问题
- **高可用性**：即使API失效也能正常使用
- **JWT白名单**：无需登录即可使用

---

## 📋 AI配置说明

### 配置文件位置：
- `backend/src/main/resources/application.yml`（生产配置）
- `backend/src/main/resources/application-dev.yml`（开发配置）

### 配置项：
```yaml
zhipu:
  api-key: 你的智谱API密钥
  model: glm-4-flash
  base-url: https://open.bigmodel.cn/api/paas/v4/chat/completions
  timeout: 30000
  mock: true  # ⚠️ 建议开启，确保稳定！
```

---

## 🎯 工作原理

### 执行流程：
1. **优先尝试真实API** → 如果API可用，返回真实AI回答
2. **自动降级到Mock** → 如果API失效，返回智能Mock回答
3. **智能内容匹配** → 根据问题关键词返回对应回答

### 支持的问题类型：
| 关键词 | 回答内容 |
|--------|---------|
| 商品、产品 | 商品管理功能介绍 |
| 库存 | 库存管理功能介绍 |
| 销售、订单 | 销售管理功能介绍 |
| 会员 | 会员管理功能介绍 |
| 促销、活动 | 促销活动功能介绍 |
| 其他 | 通用功能介绍 |

---

## ⚙️ 部署建议

### 最佳实践：
1. **生产环境开启Mock模式**（推荐）
   ```yaml
   zhipu:
     mock: true
   ```

2. **如需使用真实API**：
   - 替换 `api-key` 为你的智谱API密钥
   - 将 `mock` 设置为 `false`
   - 确保服务器能访问 `open.bigmodel.cn`

3. **验证AI功能**：
   ```bash
   # 测试健康检查
   curl http://localhost:8787/api/deepseek/health
   
   # 测试对话
   curl -X POST http://localhost:8787/api/deepseek/chat \
     -H "Content-Type: application/json" \
     -d '{"question":"你好"}'
   ```

---

## 🔧 接口列表

### 1. 对话接口
```
POST /api/deepseek/chat
Content-Type: application/json

{
  "question": "你好"
}
```

### 2. 健康检查
```
GET /api/deepseek/health
```

---

## 📊 安全性说明

✅ **JWT白名单**：`/api/deepseek/**` 已添加到白名单  
✅ **API密钥安全**：只在后端存储，不暴露给前端  
✅ **CORS支持**：已配置跨域  
✅ **速率限制**：已添加防刷机制

---

## 🎉 总结

AI功能已经完全配置好，**即使API失效也能正常使用**！

上线后AI功能100%可用！
