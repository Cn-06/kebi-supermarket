# 克比超市 - 阿里云上线检查清单

## 📋 问题诊断 - 当前错误"登录失败"

### 🔍 快速检查步骤

#### 1. 检查后端服务是否正常运行
```bash
# 查看后端服务状态
ps aux | grep java

# 查看日志
tail -f /path/to/your/logfile.log
```

#### 2. 检查数据库连接
```bash
# 测试数据库连接
mysql -h your-rds-address -u username -p
```

#### 3. 检查端口是否开放
```bash
# 检查8080端口
netstat -tlnp | grep 8080

# 测试API是否响应
curl http://localhost:8080/api/health
```

#### 4. 检查CORS配置
- 后端已更新，现在支持所有HTTP/HTTPS源
- **需要重新构建并重启后端服务**

---

## 🛠️ 完整部署步骤

### 第一步：重新构建后端（重要！）
```bash
cd backend
mvn clean package -DskipTests
```

### 第二步：重启后端服务
```bash
# 停止旧服务
kill -9 <old-process-id>

# 启动新服务（设置必要的环境变量）
export DB_HOST=your-rds-address
export DB_PORT=3306
export DB_NAME=kebi_supermarket
export DB_USERNAME=your-username
export DB_PASSWORD=your-password
export JWT_SECRET=your-secure-secret-key

nohup java -jar target/kebi-supermarket-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod > app.log 2>&1 &
```

### 第三步：重新构建前端
```bash
cd frontend
npm install
npm run build
```

### 第四步：上传前端文件到Nginx
```bash
# 将 dist 目录内容上传到服务器
# /var/www/kebi-supermarket/dist/
```

### 第五步：配置并重启Nginx
```bash
# 测试配置
nginx -t

# 重启Nginx
systemctl restart nginx
# 或者
nginx -s reload
```

---

## 🔧 常见问题解决方案

### 问题1：登录失败（CORS）
**症状**：浏览器控制台报 CORS 错误  
**解决方案**：
- ✅ 已修复：CORS现在支持所有源
- 重新构建后端并重启

### 问题2：请求超时
**症状**：显示"请求超时，请稍后重试"  
**解决方案**：
- 检查后端服务是否正常运行
- 检查防火墙端口是否开放
- 检查数据库连接是否正常

### 问题3：数据库连接失败
**症状**：后端日志显示数据库连接错误  
**解决方案**：
- 检查RDS白名单配置（允许服务器IP访问）
- 确认数据库用户名密码正确
- 确认数据库名正确

### 问题4：前端页面404
**症状**：刷新页面显示404  
**解决方案**：
- 确认Nginx配置了 `try_files $uri $uri/ /index.html;`

---

## 📝 环境变量配置清单

在阿里云服务器上设置以下环境变量：

```bash
# 数据库配置
export DB_HOST=your-rds-addr.mysql.rds.aliyuncs.com
export DB_PORT=3306
export DB_NAME=kebi_supermarket
export DB_USERNAME=your_db_user
export DB_PASSWORD=your_db_password

# JWT密钥（生产环境必须设置）
export JWT_SECRET=your_secure_jwt_secret_key_here_change_it

# 服务器端口
export SERVER_PORT=8080

# 支付宝支付配置（可选）
export ALIPAY_APP_ID=your_app_id
export ALIPAY_PRIVATE_KEY=your_private_key
export ALIPAY_PUBLIC_KEY=alipay_public_key
export ALIPAY_GATEWAY=openapi.alipay.com
export ALIPAY_SANDBOX=false
export ALIPAY_NOTIFY_URL=https://your-domain.com/api/payment/alipay/notify

# AI API密钥（可选）
export ZHIPU_API_KEY=your_zhipu_api_key
```

---

## ✅ 部署验证检查清单

- [ ] 后端服务正常运行在8080端口
- [ ] 前端构建成功
- [ ] Nginx配置正确并重启
- [ ] 数据库连接正常
- [ ] API接口可正常访问
- [ ] 登录功能正常
- [ ] 商品列表能正常显示
- [ ] 支付功能（如需要）已配置

---

## 🚨 紧急问题？

如果问题持续，请检查：
1. 浏览器控制台（F12）的错误信息
2. 后端服务日志
3. Nginx访问日志和错误日志

有问题随时联系！
