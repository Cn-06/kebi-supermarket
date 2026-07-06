# 支付宝沙箱支付配置指南

本指南将帮助您配置真实的支付宝沙箱支付功能。

## 📋 配置步骤

### 1. 注册支付宝开放平台账号

1. 访问 [支付宝开放平台](https://open.alipay.com/)
2. 使用支付宝账号登录
3. 进入"开发者中心" -> "沙箱环境"

### 2. 获取沙箱环境参数

在沙箱环境中，您需要获取以下参数：

- **APPID**：应用ID
- **支付宝公钥**：用于验证签名
- **应用私钥**：用于签名请求

### 3. 配置环境变量

编辑项目根目录的 `.env` 文件（或创建新文件）：

```bash
# 数据库配置
DB_HOST=localhost
DB_PORT=3306
DB_NAME=kebi_supermarket
DB_USERNAME=root
DB_PASSWORD=your_password

# Redis配置（可选）
REDIS_HOST=localhost
REDIS_PORT=6379

# JWT配置
JWT_SECRET=your_256_bit_secret_key
JWT_EXPIRATION=86400000

# 支付宝沙箱配置（重点）
ALIPAY_APP_ID=2021000000000000
ALIPAY_PRIVATE_KEY=your_private_key_here
ALIPAY_PUBLIC_KEY=your_alipay_public_key_here
ALIPAY_GATEWAY=openapi.alipaydev.com
ALIPAY_SANDBOX=true
ALIPAY_NOTIFY_URL=http://localhost:8080/api/payment/alipay/notify
```

### 4. 获取APPID

1. 登录沙箱环境后，在"我的应用"中查看
2. 或访问：https://open.alipay.com/develop/sandbox/app

### 5. 生成密钥对

#### Windows PowerShell 生成RSA2密钥：

```powershell
# 1. 安装OpenSSL（如果没有）
# 推荐使用Git Bash或下载OpenSSL for Windows

# 2. 生成应用私钥（2048位）
openssl genrsa -out app_private_key.pem 2048

# 3. 生成应用公钥
openssl rsa -in app_private_key.pem -pubout -out app_public_key.pem

# 4. 将私钥转换为PKCS8格式（支付宝推荐）
openssl pkcs8 -topk8 -inform PEM -outform PEM -in app_private_key.pem -out app_private_key_pkcs8.pem -nocrypt
```

#### 获取支付宝公钥：

1. 在沙箱环境的"接口加签方式"中设置
2. 选择"RSA2(SHA256)密钥"
3. 将第3步生成的**应用公钥**粘贴到支付宝
4. 支付宝会生成**支付宝公钥**，保存下来

### 6. 格式化密钥

确保密钥格式正确（去掉换行和注释）：

**应用私钥格式：**
```
MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQC......
（应该是单行，去掉-----BEGIN RSA PRIVATE KEY-----等标记）
```

**支付宝公钥格式：**
```
MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA......
（应该是单行，去掉-----BEGIN PUBLIC KEY-----等标记）
```

## 🔧 后端配置

### application.yml 中的配置

```yaml
alipay:
  app-id: ${ALIPAY_APP_ID:}
  private-key: ${ALIPAY_PRIVATE_KEY:}
  alipay-public-key: ${ALIPAY_PUBLIC_KEY:}
  gateway: ${ALIPAY_GATEWAY:openapi.alipaydev.com}
  sandbox: ${ALIPAY_SANDBOX:true}
  notify-url: ${ALIPAY_NOTIFY_URL:http://localhost:8080/api/payment/alipay/notify}
```

## 📱 测试支付流程

### 1. 启动后端服务

```bash
cd backend
mvn spring-boot:run
```

### 2. 启动前端服务

```bash
cd frontend
npm run dev
```

### 3. 测试步骤

1. 访问商城首页
2. 添加商品到购物车
3. 点击结算
4. 选择支付宝支付
5. 点击"确认支付"

如果配置正确：
- 将显示"正在跳转支付宝支付页面..."
- 自动跳转到支付宝支付页面
- 可以使用沙箱版支付宝App或网页版完成支付

### 4. 沙箱版支付宝App

下载并安装沙箱版支付宝App：
- Android：使用模拟器安装沙箱版APK
- iOS：使用TestFlight安装沙箱版

沙箱版支付宝登录账号密码在沙箱环境中查看。

## ❗ 常见问题

### 1. 报"ACONTEXT"错误

**原因**：密钥格式不正确或参数缺失

**解决**：
- 确保私钥是PKCS8格式
- 确保支付宝公钥正确
- 检查APPID是否正确

### 2. 报"签名验证失败"

**原因**：公钥私钥不匹配

**解决**：
- 检查应用公钥是否与设置在支付宝的一致
- 检查应用私钥是否正确

### 3. 无法跳转支付页面

**原因**：沙箱网关配置错误

**解决**：
- 确保使用 `openapi.alipaydev.com`
- 生产环境使用 `openapi.alipay.com`

### 4. 支付成功但订单未更新

**原因**：没有配置回调地址或回调失败

**解决**：
- 配置公网可访问的回调地址
- 或使用模拟支付完成测试

## 🔒 安全注意事项

1. **不要将私钥提交到Git**
   - 添加到 `.gitignore`
   - 使用环境变量管理

2. **生产环境不要使用沙箱配置**
   - 切换到正式网关
   - 使用正式的密钥

3. **敏感信息加密**
   - 生产环境使用配置中心
   - 定期更换密钥

## 📞 获取帮助

如果遇到问题，请检查：

1. 所有必需参数都已配置
2. 密钥格式正确（单行，无标记）
3. 沙箱环境已激活
4. 后端服务已启动
5. 前端代理配置正确

## 🎯 后续优化

- [ ] 添加真实的支付回调通知
- [ ] 支持退款功能
- [ ] 添加交易流水记录
- [ ] 集成微信支付沙箱
