# 🔴 登录失败快速排查指南

## 立即检查清单

### 1. 检查后端服务是否运行
```bash
# 检查Java进程
ps aux | grep java

# 检查端口是否监听
netstat -tlnp | grep 8080
```

**正常输出示例：**
```
root      12345  0.0  5.0 123456 78900 ?        Sl   10:00   0:30 java -jar kebi-supermarket-0.0.1-SNAPSHOT.jar
tcp        0      0 0.0.0.0:8080            0.0.0.0:*               LISTEN      12345/java
```

**如果没有输出：** 后端服务没有启动或启动失败

---

### 2. 检查后端日志（最重要！）
```bash
# 查看最近的日志
tail -n 100 /path/to/backend/logs/app.log

# 或者查看当前目录的日志
tail -n 100 nohup.out
```

**常见错误：**
- `Connection refused` - 数据库连接失败
- `Access denied` - 数据库用户名/密码错误
- `Unknown database` - 数据库名称错误
- `Failed to bind` - 端口8080被占用

---

### 3. 测试API是否可访问
```bash
# 在服务器本地测试
curl http://localhost:8080/api/health

# 测试登录接口
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'
```

**正常响应：**
```json
{"code":200,"message":"success","data":{"token":"..."}}
```

---

### 4. 检查阿里云安全组
登录阿里云控制台 → 云服务器ECS → 安全组 → 配置规则

确保以下端口已开放：
| 端口 | 协议 | 来源 |
|------|------|------|
| 80 | TCP | 0.0.0.0/0 |
| 443 | TCP | 0.0.0.0/0 |
| 8080 | TCP | 0.0.0.0/0 或 仅允许内网 |

---

### 5. 检查Nginx配置
```bash
# 测试配置是否正确
nginx -t

# 查看Nginx日志
tail -n 50 /var/log/nginx/error.log
tail -n 50 /var/log/nginx/access.log
```

---

### 6. 检查前端浏览器控制台（F12）
打开浏览器开发者工具 → 网络(Network)标签 → 查看请求

**常见问题：**
- **CORS错误** - 跨域问题（已修复，但需要重新部署后端）
- **404 Not Found** - API路径错误或后端未启动
- **502 Bad Gateway** - Nginx无法连接到后端
- **ERR_CONNECTION_TIMED_OUT** - 服务器端口未开放

---

## 🚀 快速修复步骤

### 第一步：确保后端正确启动

```bash
# 进入后端目录
cd /path/to/backend

# 设置环境变量（根据你的实际配置修改）
export DB_HOST=your-rds.mysql.rds.aliyuncs.com
export DB_PORT=3306
export DB_NAME=kebi_supermarket
export DB_USERNAME=your_username
export DB_PASSWORD=your_password
export JWT_SECRET=your_secure_secret

# 停止旧服务（如果存在）
kill -9 $(ps aux | grep java | grep -v grep | awk '{print $2}') 2>/dev/null || true

# 启动新服务
nohup java -jar kebi-supermarket-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod > app.log 2>&1 &

# 等待5秒后检查
sleep 5 && tail -n 20 app.log
```

### 第二步：测试API

```bash
# 测试健康检查接口
curl http://localhost:8080/api/health

# 测试登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'
```

### 第三步：检查前端

确保前端打包后上传到正确位置：
```
/var/www/kebi-supermarket/dist/
├── index.html
├── assets/
└── ...
```

---

## 📋 必做检查清单

| 检查项 | 命令 | 状态 |
|--------|------|------|
| 后端运行 | `ps aux | grep java` | ⬜ |
| 8080端口监听 | `netstat -tlnp | grep 8080` | ⬜ |
| 安全组开放80/443/8080 | 阿里云控制台 | ⬜ |
| Nginx配置正确 | `nginx -t` | ⬜ |
| API健康检查 | `curl http://localhost:8080/api/health` | ⬜ |
| 数据库连接测试 | `mysql -h your-rds -u user -p` | ⬜ |
| 前端静态文件存在 | `ls /var/www/kebi-supermarket/dist/` | ⬜ |

---

## 🚨 常见问题解决方案

### 问题1：请求超时
**原因**：后端服务未启动或端口未开放  
**解决方案**：
1. 启动后端服务
2. 在阿里云安全组开放8080端口

### 问题2：登录失败（但API能访问）
**原因**：用户名密码错误或数据库连接问题  
**解决方案**：
1. 检查数据库中用户表的数据
2. 确认环境变量配置正确
3. 查看后端日志确认错误原因

### 问题3：CORS错误
**原因**：后端CORS配置不允许前端域名  
**解决方案**：
1. 已修复CORS配置（支持所有域名）
2. 需要重新构建并部署后端

### 问题4：Nginx 502错误
**原因**：Nginx无法连接到后端  
**解决方案**：
1. 确认后端在8080端口运行
2. 检查Nginx配置中的proxy_pass是否正确

---

## 📞 紧急支持

如果以上步骤都无法解决，请提供：

1. **后端日志**：`tail -n 50 app.log`
2. **Nginx日志**：`tail -n 50 /var/log/nginx/error.log`
3. **浏览器控制台截图**（F12 → 网络标签）
4. **安全组配置截图**

我会帮你快速定位问题！
